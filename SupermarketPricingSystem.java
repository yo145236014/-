import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * COMPLETE SUPERMARKET PRICING SYSTEM - FIXED VERSION
 * ===================================================
 */

public class SupermarketPricingSystem {

    public static void main(String[] args) {
        System.out.println("SUPERMARKET PRICING SYSTEM");
        System.out.println("==========================\n");
        
        // Run demonstration of all features
        demonstrateAllFeatures();
        
        System.out.println("\n" + "=".repeat(50) + "\n");
        
        // Run automated tests
        runAllTests();
    }
    
    // ==================== CORE BUSINESS CLASSES ====================
    
    abstract static class Fruit {
        protected String name;
        protected BigDecimal pricePerJin;
        
        public Fruit(String name, BigDecimal pricePerJin) {
            this.name = name;
            this.pricePerJin = pricePerJin;
        }
        
        public BigDecimal calculatePrice(int quantity) {
            if (quantity < 0) {
                throw new IllegalArgumentException("Quantity cannot be negative");
            }
            return pricePerJin.multiply(BigDecimal.valueOf(quantity));
        }
        
        public String getName() {
            return name;
        }
        
        public BigDecimal getPricePerJin() {
            return pricePerJin;
        }
        
        @Override
        public String toString() {
            return name + " (¥" + pricePerJin + "/jin)";
        }
        
        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            Fruit fruit = (Fruit) obj;
            return Objects.equals(name, fruit.name) && 
                   Objects.equals(pricePerJin, fruit.pricePerJin);
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(name, pricePerJin);
        }
    }

    static class Apple extends Fruit {
        public Apple() {
            super("Apple", new BigDecimal("8.00"));
        }
    }

    static class Strawberry extends Fruit {
        private boolean discountEnabled = false;
        private BigDecimal discountRate = new BigDecimal("1.00");
        
        public Strawberry() {
            super("Strawberry", new BigDecimal("13.00"));
        }
        
        public void enableDiscount() {
            this.discountEnabled = true;
            this.discountRate = new BigDecimal("0.80");
        }
        
        public void disableDiscount() {
            this.discountEnabled = false;
            this.discountRate = new BigDecimal("1.00");
        }
        
        @Override
        public BigDecimal calculatePrice(int quantity) {
            BigDecimal basePrice = super.calculatePrice(quantity);
            if (discountEnabled) {
                return basePrice.multiply(discountRate)
                               .setScale(2, RoundingMode.HALF_UP);
            }
            return basePrice.setScale(2, RoundingMode.HALF_UP);
        }
        
        public boolean isDiscountEnabled() {
            return discountEnabled;
        }
        
        @Override
        public boolean equals(Object obj) {
            if (!super.equals(obj)) return false;
            Strawberry other = (Strawberry) obj;
            return discountEnabled == other.discountEnabled && 
                   Objects.equals(discountRate, other.discountRate);
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), discountEnabled, discountRate);
        }
        
        @Override
        public String toString() {
            return super.toString() + (discountEnabled ? " [20% OFF]" : "");
        }
    }

    static class Mango extends Fruit {
        public Mango() {
            super("Mango", new BigDecimal("20.00"));
        }
        
        @Override
        public BigDecimal calculatePrice(int quantity) {
            return super.calculatePrice(quantity).setScale(2, RoundingMode.HALF_UP);
        }
    }

    interface Promotion {
        BigDecimal applyPromotion(Map<Fruit, Integer> items, BigDecimal originalTotal);
        String getDescription();
    }

    static class FullReductionPromotion implements Promotion {
        private static final BigDecimal THRESHOLD = new BigDecimal("100.00");
        private static final BigDecimal REDUCTION = new BigDecimal("10.00");
        
        @Override
        public BigDecimal applyPromotion(Map<Fruit, Integer> items, BigDecimal originalTotal) {
            if (originalTotal.compareTo(THRESHOLD) < 0) {
                return originalTotal;
            }
            
            BigDecimal segments = originalTotal.divide(THRESHOLD, 0, RoundingMode.FLOOR);
            BigDecimal totalReduction = segments.multiply(REDUCTION);
            
            BigDecimal finalPrice = originalTotal.subtract(totalReduction);
            return finalPrice.setScale(2, RoundingMode.HALF_UP).max(BigDecimal.ZERO);
        }
        
        @Override
        public String getDescription() {
            return "¥10 off for every ¥100 spent";
        }
    }

    static class ShoppingCart {
        private Map<Fruit, Integer> items = new LinkedHashMap<>();
        private List<Promotion> promotions = new ArrayList<>();
        
        public void addFruit(Fruit fruit, int quantity) {
            if (quantity < 0) {
                throw new IllegalArgumentException("Quantity cannot be negative");
            }
            if (quantity > 0) {
                items.put(fruit, items.getOrDefault(fruit, 0) + quantity);
            }
        }
        
        public void addPromotion(Promotion promotion) {
            promotions.add(promotion);
        }
        
        public BigDecimal calculateTotal() {
            BigDecimal total = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            for (Map.Entry<Fruit, Integer> entry : items.entrySet()) {
                Fruit fruit = entry.getKey();
                int quantity = entry.getValue();
                total = total.add(fruit.calculatePrice(quantity));
            }
            
            for (Promotion promotion : promotions) {
                total = promotion.applyPromotion(items, total);
            }
            
            return total.setScale(2, RoundingMode.HALF_UP);
        }
        
        public void clear() {
            items.clear();
            promotions.clear();
        }
        
        public Map<Fruit, Integer> getItems() {
            return new LinkedHashMap<>(items);
        }
        
        public List<Promotion> getPromotions() {
            return new ArrayList<>(promotions);
        }
        
        public void displayReceipt() {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("              SHOPPING RECEIPT");
            System.out.println("=".repeat(50));
            System.out.printf("%-15s %8s %8s %12s%n", "ITEM", "PRICE", "QTY", "SUBTOTAL");
            System.out.println("-".repeat(50));
            
            BigDecimal subtotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            for (Map.Entry<Fruit, Integer> entry : items.entrySet()) {
                Fruit fruit = entry.getKey();
                int quantity = entry.getValue();
                BigDecimal itemTotal = fruit.calculatePrice(quantity);
                subtotal = subtotal.add(itemTotal);
                
                System.out.printf("%-15s ¥%-8s %6d jin ¥%10s",
                    fruit.getName(), 
                    fruit.getPricePerJin(),
                    quantity,
                    itemTotal);
                
                if (fruit instanceof Strawberry && ((Strawberry) fruit).isDiscountEnabled()) {
                    System.out.print(" (20% OFF)");
                }
                System.out.println();
            }
            
            System.out.println("-".repeat(50));
            System.out.printf("%-31s ¥%10s%n", "SUBTOTAL:", subtotal);
            
            if (!promotions.isEmpty()) {
                System.out.println("-".repeat(50));
                System.out.println("PROMOTIONS APPLIED:");
                for (Promotion promotion : promotions) {
                    System.out.println("  * " + promotion.getDescription());
                }
            }
            
            BigDecimal finalTotal = calculateTotal();
            System.out.println("-".repeat(50));
            System.out.printf("%-31s ¥%10s%n", "FINAL TOTAL:", finalTotal);
            System.out.println("=".repeat(50));
        }
    }
    
    // ==================== CUSTOMER FUNCTIONS ====================
    
    public static BigDecimal calculateForCustomerA(int appleJin, int strawberryJin) {
        ShoppingCart cart = new ShoppingCart();
        cart.addFruit(new Apple(), appleJin);
        cart.addFruit(new Strawberry(), strawberryJin);
        return cart.calculateTotal();
    }

    public static BigDecimal calculateForCustomerB(int appleJin, int strawberryJin, int mangoJin) {
        ShoppingCart cart = new ShoppingCart();
        cart.addFruit(new Apple(), appleJin);
        cart.addFruit(new Strawberry(), strawberryJin);
        cart.addFruit(new Mango(), mangoJin);
        return cart.calculateTotal();
    }

    public static BigDecimal calculateForCustomerC(int appleJin, int strawberryJin, int mangoJin) {
        ShoppingCart cart = new ShoppingCart();
        cart.addFruit(new Apple(), appleJin);
        
        Strawberry strawberry = new Strawberry();
        strawberry.enableDiscount();
        cart.addFruit(strawberry, strawberryJin);
        
        cart.addFruit(new Mango(), mangoJin);
        return cart.calculateTotal();
    }

    public static BigDecimal calculateForCustomerD(int appleJin, int strawberryJin, int mangoJin) {
        ShoppingCart cart = new ShoppingCart();
        cart.addFruit(new Apple(), appleJin);
        cart.addFruit(new Strawberry(), strawberryJin);
        cart.addFruit(new Mango(), mangoJin);
        
        cart.addPromotion(new FullReductionPromotion());
        return cart.calculateTotal();
    }
    
    // ==================== DEMONSTRATION ====================
    
    private static void demonstrateAllFeatures() {
        System.out.println("DEMONSTRATION: FOUR CUSTOMER SCENARIOS");
        System.out.println("-".repeat(50));
        
        // Customer A
        System.out.println("\nCUSTOMER A: Apples and Strawberries only");
        ShoppingCart cartA = new ShoppingCart();
        cartA.addFruit(new Apple(), 3);
        cartA.addFruit(new Strawberry(), 2);
        cartA.displayReceipt();
        
        // Customer B
        System.out.println("\nCUSTOMER B: Adds Mangoes");
        ShoppingCart cartB = new ShoppingCart();
        cartB.addFruit(new Apple(), 2);
        cartB.addFruit(new Strawberry(), 1);
        cartB.addFruit(new Mango(), 2);
        cartB.displayReceipt();
        
        // Customer C
        System.out.println("\nCUSTOMER C: Strawberries 20% off");
        ShoppingCart cartC = new ShoppingCart();
        cartC.addFruit(new Apple(), 2);
        Strawberry strawberryC = new Strawberry();
        strawberryC.enableDiscount();
        cartC.addFruit(strawberryC, 2);
        cartC.addFruit(new Mango(), 1);
        cartC.displayReceipt();
        
        // Customer D
        System.out.println("\nCUSTOMER D: ¥10 off for every ¥100");
        ShoppingCart cartD = new ShoppingCart();
        cartD.addFruit(new Apple(), 5);
        cartD.addFruit(new Strawberry(), 5);
        cartD.addFruit(new Mango(), 3);
        cartD.addPromotion(new FullReductionPromotion());
        cartD.displayReceipt();
        
        // Comprehensive example
        System.out.println("\nCOMPREHENSIVE EXAMPLE: 20% off + ¥10 off for every ¥100");
        ShoppingCart cartComprehensive = new ShoppingCart();
        cartComprehensive.addFruit(new Apple(), 4);
        Strawberry strawberryComp = new Strawberry();
        strawberryComp.enableDiscount();
        cartComprehensive.addFruit(strawberryComp, 3);
        cartComprehensive.addFruit(new Mango(), 2);
        cartComprehensive.addPromotion(new FullReductionPromotion());
        cartComprehensive.displayReceipt();
    }
    
    // ==================== COMPREHENSIVE TESTING ====================
    
    private static void runAllTests() {
        System.out.println("AUTOMATED TEST RESULTS");
        System.out.println("-".repeat(50));
        
        int totalTests = 0;
        int passedTests = 0;
        
        // Test all components
        totalTests += 6;
        passedTests += testAppleClass() ? 1 : 0;
        passedTests += testStrawberryClass() ? 1 : 0;
        passedTests += testMangoClass() ? 1 : 0;
        passedTests += testShoppingCartClass() ? 1 : 0;
        passedTests += testPromotionClass() ? 1 : 0;
        passedTests += testCustomerScenarios() ? 1 : 0;
        
        System.out.println("\n" + "=".repeat(50));
        System.out.printf("TEST SUMMARY: %d/%d PASSED%n", passedTests, totalTests);
        if (passedTests == totalTests) {
            System.out.println("[PASS] ALL TESTS PASSED!");
        } else {
            System.out.println("[FAIL] SOME TESTS FAILED");
        }
    }
    
    private static boolean testAppleClass() {
        System.out.println("\nTESTING APPLE CLASS:");
        boolean allPassed = true;
        try {
            Apple apple = new Apple();
            allPassed &= assertEqual("Apple name", "Apple", apple.getName());
            allPassed &= assertEqual("Apple price", new BigDecimal("8.00"), apple.getPricePerJin());
            allPassed &= assertEqual("0 jin apples", new BigDecimal("0.00"), apple.calculatePrice(0));
            allPassed &= assertEqual("1 jin apples", new BigDecimal("8.00"), apple.calculatePrice(1));
            allPassed &= assertEqual("5 jin apples", new BigDecimal("40.00"), apple.calculatePrice(5));
            
            try {
                apple.calculatePrice(-1);
                System.out.println("  [FAIL] Negative quantity test failed: No exception thrown");
                allPassed = false;
            } catch (IllegalArgumentException e) {
                System.out.println("  [PASS] Negative quantity test: Exception thrown correctly");
            }
            
            if (allPassed) {
                System.out.println("  [PASS] Apple class tests passed");
            }
            return allPassed;
        } catch (AssertionError e) {
            System.out.println("  [FAIL] Apple class test failed: " + e.getMessage());
            return false;
        }
    }
    
    private static boolean testStrawberryClass() {
        System.out.println("\nTESTING STRAWBERRY CLASS:");
        boolean allPassed = true;
        try {
            Strawberry strawberry = new Strawberry();
            allPassed &= assertEqual("Strawberry name", "Strawberry", strawberry.getName());
            allPassed &= assertEqual("Strawberry price", new BigDecimal("13.00"), strawberry.getPricePerJin());
            allPassed &= assertFalse("No discount by default", strawberry.isDiscountEnabled());
            
            // Test without discount
            allPassed &= assertEqual("No discount: 0 jin", new BigDecimal("0.00"), strawberry.calculatePrice(0));
            allPassed &= assertEqual("No discount: 2 jin", new BigDecimal("26.00"), strawberry.calculatePrice(2));
            
            // Test with discount
            strawberry.enableDiscount();
            allPassed &= assertTrue("Discount enabled", strawberry.isDiscountEnabled());
            allPassed &= assertEqual("20% off: 2 jin", new BigDecimal("20.80"), strawberry.calculatePrice(2));
            allPassed &= assertEqual("20% off: 3 jin", new BigDecimal("31.20"), strawberry.calculatePrice(3));
            allPassed &= assertEqual("20% off: 10 jin", new BigDecimal("104.00"), strawberry.calculatePrice(10));
            
            // Test disable discount
            strawberry.disableDiscount();
            allPassed &= assertFalse("Discount disabled", strawberry.isDiscountEnabled());
            allPassed &= assertEqual("After disabling: 2 jin", new BigDecimal("26.00"), strawberry.calculatePrice(2));
            
            if (allPassed) {
                System.out.println("  [PASS] Strawberry class tests passed");
            }
            return allPassed;
        } catch (AssertionError e) {
            System.out.println("  [FAIL] Strawberry class test failed: " + e.getMessage());
            return false;
        }
    }
    
    private static boolean testMangoClass() {
        System.out.println("\nTESTING MANGO CLASS:");
        boolean allPassed = true;
        try {
            Mango mango = new Mango();
            allPassed &= assertEqual("Mango name", "Mango", mango.getName());
            allPassed &= assertEqual("Mango price", new BigDecimal("20.00"), mango.getPricePerJin());
            allPassed &= assertEqual("0 jin mangoes", new BigDecimal("0.00"), mango.calculatePrice(0));
            allPassed &= assertEqual("1 jin mangoes", new BigDecimal("20.00"), mango.calculatePrice(1));
            allPassed &= assertEqual("5 jin mangoes", new BigDecimal("100.00"), mango.calculatePrice(5));
            
            if (allPassed) {
                System.out.println("  [PASS] Mango class tests passed");
            }
            return allPassed;
        } catch (AssertionError e) {
            System.out.println("  [FAIL] Mango class test failed: " + e.getMessage());
            return false;
        }
    }
    
    private static boolean testShoppingCartClass() {
        System.out.println("\nTESTING SHOPPING CART CLASS:");
        boolean allPassed = true;
        try {
            ShoppingCart cart = new ShoppingCart();
            
            // Test empty cart
            allPassed &= assertEqual("Empty cart", new BigDecimal("0.00"), cart.calculateTotal());
            allPassed &= assertTrue("Empty cart items", cart.getItems().isEmpty());
            
            // Test adding items
            cart.addFruit(new Apple(), 2);
            cart.addFruit(new Strawberry(), 3);
            allPassed &= assertEqual("2 apples + 3 strawberries", new BigDecimal("55.00"), cart.calculateTotal());
            allPassed &= assertEqual("Item count", 2, cart.getItems().size());
            
            // Test adding same fruit multiple times
            cart.addFruit(new Apple(), 3);
            allPassed &= assertEqual("After adding more apples", new BigDecimal("79.00"), cart.calculateTotal());
            
            // Test clear
            cart.clear();
            allPassed &= assertEqual("After clearing", new BigDecimal("0.00"), cart.calculateTotal());
            allPassed &= assertTrue("Items after clearing", cart.getItems().isEmpty());
            
            // Test zero quantity
            cart.addFruit(new Apple(), 0);
            allPassed &= assertEqual("Adding 0 jin", new BigDecimal("0.00"), cart.calculateTotal());
            
            // Test negative quantity
            try {
                cart.addFruit(new Apple(), -1);
                System.out.println("  [FAIL] Negative quantity test failed: No exception thrown");
                allPassed = false;
            } catch (IllegalArgumentException e) {
                System.out.println("  [PASS] Negative quantity test: Exception thrown correctly");
            }
            
            if (allPassed) {
                System.out.println("  [PASS] Shopping cart tests passed");
            }
            return allPassed;
        } catch (AssertionError e) {
            System.out.println("  [FAIL] Shopping cart test failed: " + e.getMessage());
            return false;
        }
    }
    
    private static boolean testPromotionClass() {
        System.out.println("\nTESTING PROMOTION CLASS:");
        boolean allPassed = true;
        try {
            FullReductionPromotion promotion = new FullReductionPromotion();
            allPassed &= assertTrue("Promotion description", promotion.getDescription().contains("¥10 off"));
            
            Map<Fruit, Integer> emptyItems = new HashMap<>();
            
            // Test below threshold
            allPassed &= assertEqual("¥99 - no discount", new BigDecimal("99.00"), 
                       promotion.applyPromotion(emptyItems, new BigDecimal("99.00")));
            allPassed &= assertEqual("¥99.99 - no discount", new BigDecimal("99.99"), 
                       promotion.applyPromotion(emptyItems, new BigDecimal("99.99")));
            
            // Test at threshold
            allPassed &= assertEqual("¥100 - ¥10 off", new BigDecimal("90.00"), 
                       promotion.applyPromotion(emptyItems, new BigDecimal("100.00")));
            
            // Test above threshold
            allPassed &= assertEqual("¥150 - ¥10 off", new BigDecimal("140.00"), 
                       promotion.applyPromotion(emptyItems, new BigDecimal("150.00")));
            
            // Test multiple reductions
            allPassed &= assertEqual("¥299 - ¥20 off", new BigDecimal("279.00"), 
                       promotion.applyPromotion(emptyItems, new BigDecimal("299.00")));
            allPassed &= assertEqual("¥500 - ¥50 off", new BigDecimal("450.00"), 
                       promotion.applyPromotion(emptyItems, new BigDecimal("500.00")));
            
            if (allPassed) {
                System.out.println("  [PASS] Promotion class tests passed");
            }
            return allPassed;
        } catch (AssertionError e) {
            System.out.println("  [FAIL] Promotion class test failed: " + e.getMessage());
            return false;
        }
    }
    
    private static boolean testCustomerScenarios() {
        System.out.println("\nTESTING CUSTOMER SCENARIOS:");
        boolean allPassed = true;
        try {
            // Customer A: 3 apples + 2 strawberries = 24 + 26 = 50
            allPassed &= assertEqual("Customer A: 3 apples + 2 strawberries", new BigDecimal("50.00"), 
                       calculateForCustomerA(3, 2));
            
            // Customer B: 2 apples + 1 strawberry + 2 mangoes = 16 + 13 + 40 = 69
            allPassed &= assertEqual("Customer B: 2 apples + 1 strawberry + 2 mangoes", new BigDecimal("69.00"), 
                       calculateForCustomerB(2, 1, 2));
            
            // Customer C: 2 apples + 2 strawberries + 1 mango = 16 + (26*0.8) + 20 = 56.8
            allPassed &= assertEqual("Customer C: 2 apples + 2 strawberries (20% off) + 1 mango", new BigDecimal("56.80"), 
                       calculateForCustomerC(2, 2, 1));
            
            // Customer D: 5 apples + 5 strawberries + 3 mangoes = 40 + 65 + 60 = 165 - 10 = 155
            allPassed &= assertEqual("Customer D: 5 apples + 5 strawberries + 3 mangoes (¥100-¥10)", new BigDecimal("155.00"), 
                       calculateForCustomerD(5, 5, 3));
            
            // Edge cases
            allPassed &= assertEqual("Customer A: 0 jin all fruits", new BigDecimal("0.00"), calculateForCustomerA(0, 0));
            
            // Complex scenario
            ShoppingCart cart = new ShoppingCart();
            cart.addFruit(new Apple(), 4);
            Strawberry strawberry = new Strawberry();
            strawberry.enableDiscount();
            cart.addFruit(strawberry, 3);
            cart.addFruit(new Mango(), 2);
            cart.addPromotion(new FullReductionPromotion());
            allPassed &= assertEqual("Complex: 20% off + ¥100-¥10", new BigDecimal("93.20"), cart.calculateTotal());
            
            if (allPassed) {
                System.out.println("  [PASS] Customer scenario tests passed");
            }
            return allPassed;
        } catch (AssertionError e) {
            System.out.println("  [FAIL] Customer scenario test failed: " + e.getMessage());
            return false;
        }
    }
    
    // ==================== TEST UTILITIES ====================
    
    private static boolean assertEqual(String testName, Object expected, Object actual) {
        boolean success;
        
        if (expected instanceof BigDecimal && actual instanceof BigDecimal) {
            // Compare BigDecimals by value (ignore scale)
            success = ((BigDecimal) expected).compareTo((BigDecimal) actual) == 0;
        } else {
            success = Objects.equals(expected, actual);
        }
        
        if (success) {
            System.out.println("  [PASS] " + testName);
        } else {
            System.out.println("  [FAIL] " + testName + ": Expected " + expected + ", got " + actual);
        }
        return success;
    }
    
    private static boolean assertTrue(String testName, boolean condition) {
        if (condition) {
            System.out.println("  [PASS] " + testName);
            return true;
        } else {
            System.out.println("  [FAIL] " + testName + ": Expected true, got false");
            return false;
        }
    }
    
    private static boolean assertFalse(String testName, boolean condition) {
        if (!condition) {
            System.out.println("  [PASS] " + testName);
            return true;
        } else {
            System.out.println("  [FAIL] " + testName + ": Expected false, got true");
            return false;
        }
    }
}
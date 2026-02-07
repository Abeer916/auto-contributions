// LEARNING OBJECTIVE: This tutorial will teach you how to build a custom object validation framework
// using Java Annotations and Reflection. You'll learn to define custom annotations,
// apply them to class fields, and then use reflection to dynamically inspect those annotations
// and enforce validation rules at runtime, ensuring data integrity.

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

// --- 1. Custom Validation Annotations ---
// These are markers we can attach to fields in our classes.
// They tell our validator what rules to apply.

// @Retention(RetentionPolicy.RUNTIME) makes sure the annotation is available at runtime
// via reflection. Without this, reflection wouldn't see it.
@Retention(RetentionPolicy.RUNTIME)
// @Target(ElementType.FIELD) means this annotation can only be applied to class fields.
@Target(ElementType.FIELD)
@interface NotNull {
    // This annotation doesn't need any parameters, just its presence is enough.
}

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@interface MinLength {
    // An annotation parameter 'value' to specify the minimum allowed length.
    int value();
}

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@interface Max {
    // An annotation parameter 'value' to specify the maximum allowed numeric value.
    double value();
}


// --- 2. The Custom Validator Framework ---
// This class contains the logic to inspect an object and validate it based on our annotations.
class ObjectValidator {

    // The core validation method. It takes any Java object.
    public static List<String> validate(Object obj) throws IllegalAccessException {
        // We'll store all validation errors in this list.
        List<String> errors = new ArrayList<>();

        // Get all fields declared in the object's class.
        // This includes private fields, which is essential for comprehensive validation.
        Field[] fields = obj.getClass().getDeclaredFields();

        // Iterate through each field found in the object.
        for (Field field : fields) {
            // Using reflection, we might need to access private fields.
            // setAccessible(true) bypasses Java's access checks.
            field.setAccessible(true);

            // Get the actual value of the field from the given object.
            // This might throw IllegalAccessException if setAccessible(true) wasn't called
            // or if there's a security manager.
            Object fieldValue = field.get(obj);

            // --- Apply Validation Rules based on Annotations ---

            // Check for @NotNull annotation.
            if (field.isAnnotationPresent(NotNull.class)) {
                if (fieldValue == null) {
                    errors.add(field.getName() + " cannot be null.");
                }
            }

            // Check for @MinLength annotation.
            // We only apply this to String fields.
            if (field.isAnnotationPresent(MinLength.class)) {
                // Retrieve the annotation instance to get its 'value' parameter.
                MinLength minLengthAnnotation = field.getAnnotation(MinLength.class);
                if (fieldValue instanceof String) {
                    String sValue = (String) fieldValue;
                    if (sValue.length() < minLengthAnnotation.value()) {
                        errors.add(field.getName() + " must have a minimum length of " + minLengthAnnotation.value() + ".");
                    }
                } else if (fieldValue != null) {
                    // It's good practice to provide specific error messages if an annotation is misused.
                    errors.add(field.getName() + " is not a String type but has @MinLength annotation.");
                }
            }

            // Check for @Max annotation.
            // We only apply this to Number types (Integer, Double, Float, Long, etc.).
            if (field.isAnnotationPresent(Max.class)) {
                Max maxAnnotation = field.getAnnotation(Max.class);
                if (fieldValue instanceof Number) {
                    // Convert any Number type to double for consistent comparison.
                    double numericValue = ((Number) fieldValue).doubleValue();
                    if (numericValue > maxAnnotation.value()) {
                        errors.add(field.getName() + " must be less than or equal to " + maxAnnotation.value() + ".");
                    }
                } else if (fieldValue != null) {
                    errors.add(field.getName() + " is not a Number type but has @Max annotation.");
                }
            }
        }

        // Return the collected errors. An empty list means the object is valid.
        return errors;
    }
}


// --- 3. Example Usage: A Data Model with Annotations ---
class Product {
    @NotNull // This field cannot be null
    @MinLength(value = 3) // Product name must have at least 3 characters
    private String name;

    @NotNull // Price cannot be null
    @Max(value = 1000.0) // Price must not exceed 1000.0
    private Double price;

    @NotNull // Stock cannot be null
    private Integer stock;

    // Constructor to easily create Product objects
    public Product(String name, Double price, Integer stock) {
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    // Standard getters (not strictly needed for validation but good practice)
    public String getName() { return name; }
    public Double getPrice() { return price; }
    public Integer getStock() { return stock; }
}


// --- 4. Running the Validator ---
public class AnnotationValidationDemo {
    public static void main(String[] args) {
        System.out.println("--- Valid Product ---");
        // Create a product that should pass all validations.
        Product validProduct = new Product("Laptop", 750.0, 50);
        try {
            List<String> errors = ObjectValidator.validate(validProduct);
            if (errors.isEmpty()) {
                System.out.println("Product is valid!");
            } else {
                System.out.println("Validation errors found:");
                errors.forEach(System.out::println);
            }
        } catch (IllegalAccessException e) {
            System.err.println("Error accessing fields: " + e.getMessage());
        }

        System.out.println("\n--- Invalid Product (Multiple Errors) ---");
        // Create a product that violates multiple rules.
        Product invalidProduct = new Product("A", 1200.0, null); // Name too short, price too high, stock null
        try {
            List<String> errors = ObjectValidator.validate(invalidProduct);
            if (errors.isEmpty()) {
                System.out.println("Product is valid!");
            } else {
                System.out.println("Validation errors found:");
                errors.forEach(System.out::println);
            }
        } catch (IllegalAccessException e) {
            System.err.println("Error accessing fields: " + e.getMessage());
        }

        System.out.println("\n--- Another Invalid Product (MinLength type mismatch) ---");
        // A product to demonstrate an annotation applied to a wrong type (though our current validator handles it gracefully)
        // If 'name' was an Integer, @MinLength would flag it.
        Product anotherInvalid = new Product(null, 500.0, 10); // Name is null, violates @NotNull and @MinLength implicitly
        try {
            List<String> errors = ObjectValidator.validate(anotherInvalid);
            if (errors.isEmpty()) {
                System.out.println("Product is valid!");
            } else {
                System.out.println("Validation errors found:");
                errors.forEach(System.out::println);
            }
        } catch (IllegalAccessException e) {
            System.err.println("Error accessing fields: " + e.getMessage());
        }
    }
}
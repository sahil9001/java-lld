import java.util.*;

// -------- Result Wrapper --------
class ValidationResult {
    private boolean isValid;
    private List<String> errors;

    public ValidationResult() {
        this.isValid = true;
        this.errors = new ArrayList<>();
    }

    public void addError(String error) {
        this.isValid = false;
        errors.add(error);
    }

    public boolean isValid() {
        return isValid;
    }

    public List<String> getErrors() {
        return errors;
    }

    @Override
    public String toString() {
        if (isValid) return "Password is valid ✅";
        return "Password is invalid ❌\nErrors: " + String.join(", ", errors);
    }
}

// -------- Rule Interface --------
interface ValidationRule {
    ValidationResult validate(String password);
}

// -------- Individual Rules --------
class LengthRule implements ValidationRule {
    private final int minLength;
    public LengthRule(int minLength) {
        this.minLength = minLength;
    }

    public ValidationResult validate(String password) {
        ValidationResult result = new ValidationResult();
        if (password.length() < minLength) {
            result.addError("Password must be at least " + minLength + " characters long");
        }
        return result;
    }
}

class UppercaseRule implements ValidationRule {
    public ValidationResult validate(String password) {
        ValidationResult result = new ValidationResult();
        if (!password.matches(".*[A-Z].*")) {
            result.addError("Password must contain at least one uppercase letter");
        }
        return result;
    }
}

class LowercaseRule implements ValidationRule {
    public ValidationResult validate(String password) {
        ValidationResult result = new ValidationResult();
        if (!password.matches(".*[a-z].*")) {
            result.addError("Password must contain at least one lowercase letter");
        }
        return result;
    }
}

class DigitRule implements ValidationRule {
    public ValidationResult validate(String password) {
        ValidationResult result = new ValidationResult();
        if (!password.matches(".*\\d.*")) {
            result.addError("Password must contain at least one digit");
        }
        return result;
    }
}

class SpecialCharRule implements ValidationRule {
    public ValidationResult validate(String password) {
        ValidationResult result = new ValidationResult();
        if (!password.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            result.addError("Password must contain at least one special character");
        }
        return result;
    }
}

// -------- Main Validator --------
class PasswordValidator {
    private List<ValidationRule> rules = new ArrayList<>();

    public void addRule(ValidationRule rule) {
        rules.add(rule);
    }

    public ValidationResult validate(String password) {
        ValidationResult finalResult = new ValidationResult();

        for (ValidationRule rule : rules) {
            ValidationResult res = rule.validate(password);
            if (!res.isValid()) {
                for (String err : res.getErrors()) {
                    finalResult.addError(err);
                }
            }
        }
        return finalResult;
    }
}

// -------- Demo --------
public class password_validator {
    public static void main(String[] args) {
        PasswordValidator validator = new PasswordValidator();
        validator.addRule(new LengthRule(8));
        validator.addRule(new UppercaseRule());
        validator.addRule(new LowercaseRule());
        validator.addRule(new DigitRule());
        validator.addRule(new SpecialCharRule());

        String password = "Pass123";
        ValidationResult result = validator.validate(password);

        System.out.println(result);
    }
}

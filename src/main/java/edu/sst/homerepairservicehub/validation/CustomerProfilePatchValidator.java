package edu.sst.homerepairservicehub.validation;

import edu.sst.homerepairservicehub.dto.CustomerProfilePatchRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CustomerProfilePatchValidator implements ConstraintValidator<ValidCustomerProfilePatch, CustomerProfilePatchRequest> {
    @Override
    public boolean isValid(CustomerProfilePatchRequest request, ConstraintValidatorContext context) {
        if (request == null) {
            return true;
        }
        boolean valid = true;
        context.disableDefaultConstraintViolation();

        if (request.isCustomerNamePresent() && request.getCustomerName() == null) {
            addViolation(context, "customerName", "must not be null");
            valid = false;
        }
        if (request.isEmailPresent()) {
            if (request.getEmail() == null) {
                addViolation(context, "email", "must not be null");
                valid = false;
            } else if (request.getEmail().isBlank()) {
                addViolation(context, "email", "must not be blank");
                valid = false;
            }
        }
        if (request.isServiceAreaPresent() && request.getServiceArea() == null) {
            addViolation(context, "serviceArea", "must not be null");
            valid = false;
        }
        if (request.isTagsPresent() && request.getTags() == null) {
            addViolation(context, "tags", "must not be null");
            valid = false;
        }
        return valid;
    }

    private static void addViolation(ConstraintValidatorContext context, String field, String message) {
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
    }
}

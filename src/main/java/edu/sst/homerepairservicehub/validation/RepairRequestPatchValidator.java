package edu.sst.homerepairservicehub.validation;

import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RepairRequestPatchValidator implements ConstraintValidator<ValidRepairRequestPatch, RepairRequestPatchRequest> {
    @Override
    public boolean isValid(RepairRequestPatchRequest request, ConstraintValidatorContext context) {
        if (request == null) {
            return true;
        }
        boolean valid = true;
        context.disableDefaultConstraintViolation();

        if (request.isTitlePresent() && request.getTitle() == null) {
            addViolation(context, "title", "must not be null");
            valid = false;
        }
        if (request.isProblemDescriptionPresent() && request.getProblemDescription() == null) {
            addViolation(context, "problemDescription", "must not be null");
            valid = false;
        }
        if (request.isTagsPresent() && request.getTags() == null) {
            addViolation(context, "tags", "must not be null");
            valid = false;
        }
        if (request.isOwnerIdPresent() && request.getOwnerId() == null) {
            addViolation(context, "ownerId", "must not be null");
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

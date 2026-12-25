package com.edumanage.student.dto;

import java.util.List;

public record BulkImportResult(
        int totalRows,
        int importedCount,
        int skippedCount,
        List<String> errors
) {
}

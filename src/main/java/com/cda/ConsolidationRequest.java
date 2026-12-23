
package com.cda;

import java.util.List;

public class ConsolidationRequest {

    private List<String> selectedClasses;
    private String projectId;

    public ConsolidationRequest() {
    }

    public List<String> getSelectedClasses() {
        return selectedClasses;
    }

    public void setSelectedClasses(List<String> selectedClasses) {
        this.selectedClasses = selectedClasses;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }
}

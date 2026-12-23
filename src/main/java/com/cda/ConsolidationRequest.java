package com.cda;

import java.util.List;

public class ConsolidationRequest {
    private List<String> selectedClasses;
    public ConsolidationRequest(List<String> selectedClasses)
    {
        this.selectedClasses = selectedClasses;


    }
    public List<String> getSelectedClasses(){
        return selectedClasses;
    }
}

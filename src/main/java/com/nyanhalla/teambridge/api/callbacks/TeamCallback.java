package com.nyanhalla.teambridge.api.callbacks;

import com.nyanhalla.teambridge.api.UnifiedTeam;

public interface TeamCallback {

    void onSuccess(UnifiedTeam team);
    void onFailure(String error);
}

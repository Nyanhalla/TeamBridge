package com.bentobox.bentobox.api.managers;

public class RanksManager {

    public static final int OWNER_RANK = 1000;
    public static final int MEMBER_RANK = 500;
    public static final int TRUSTED_RANK = 400;

    public int getOwnerRank() { return OWNER_RANK; }
    public int getMemberRank() { return MEMBER_RANK; }
    public int getTrustedRank() { return TRUSTED_RANK; }
}

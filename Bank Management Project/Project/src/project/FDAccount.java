package project;

import java.time.LocalDateTime;

public class FDAccount {
    private int fdId;
    private int p;
    private int n;
    private LocalDateTime startDate;

    public FDAccount(int fdId, int p, int n, LocalDateTime startDate) {
        this.fdId = fdId;
        this.p = p;
        this.n = n;
        this.startDate = startDate;
    }

    public int getFdId() {
        return fdId;
    }

    public int getP() {
        return p;
    }

    public int getN() {
        return n;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }
}
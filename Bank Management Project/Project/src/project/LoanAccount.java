package project;

import java.time.LocalDateTime;

public class LoanAccount {
    private int loanId;
    private int p;
    private int n;
    private LocalDateTime startDate;

    public LoanAccount(int loanId, int p, int n, LocalDateTime startDate) {
        this.loanId = loanId;
        this.p = p;
        this.n = n;
        this.startDate = startDate;
    }

    public int getLoanId() {
        return loanId;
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
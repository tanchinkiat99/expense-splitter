package com.tanchinkiat.splitter.balance;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class DebtSimplifier {

    private record Balance(String name, BigDecimal amount) {
    }

    public static List<Transfer> simplify(Map<String, BigDecimal> nets) {
        // throw if the nets don't add up to zero (loop over nets.values())
        BigDecimal netSum = BigDecimal.ZERO;
        for (BigDecimal net : nets.values()) {
            netSum = netSum.add(net);
        }
        if (netSum.compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalArgumentException("nets must sum up to zero");
        }

        List<Balance> debtors = new ArrayList<>();
        List<Balance> creditors = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entry : nets.entrySet()) {
            String name = entry.getKey();
            BigDecimal net = entry.getValue();
            if (net.signum() < 0) {
                debtors.add(new Balance(name, net.negate())); // store as positive
            } else if (net.signum() > 0) {
                creditors.add(new Balance(name, net));
            }
        }

        // Largest first, then by name so ties always come out the same way
        Comparator<Balance> largestFirst = Comparator.comparing(Balance::amount).reversed()
                .thenComparing(Balance::name);
        debtors.sort(largestFirst);
        creditors.sort(largestFirst);

        List<Transfer> transfers = new ArrayList<>();
        int d = 0;
        int c = 0;
        while (d < debtors.size() && c < creditors.size()) {
            Balance debtor = debtors.get(d);
            Balance creditor = creditors.get(c);

            // the transfer amount is the smaller of the two (a.min(b))
            BigDecimal transferAmt = debtor.amount().min(creditor.amount());

            // add a new Transfer to transfers
            Transfer transfer = new Transfer(debtor.name(), creditor.name(), transferAmt);
            transfers.add(transfer);

            // work out what debtor has left, and store it
            BigDecimal newDebtorAmt = debtor.amount().subtract(transferAmt);
            debtors.set(d, new Balance(debtor.name(), newDebtorAmt));
            // move d forward if that person has nothing left
            if (newDebtorAmt.compareTo(BigDecimal.ZERO) == 0) {
                d++;
            }

            // work out what creditor has left, and store it
            BigDecimal newCreditorAmt = creditor.amount().subtract(transferAmt);
            creditors.set(c, new Balance(creditor.name(), newCreditorAmt));
            // move c forward if that person has nothing left
            if (newCreditorAmt.compareTo(BigDecimal.ZERO) == 0) {
                c++;
            }

        }
        return transfers;
    }
}
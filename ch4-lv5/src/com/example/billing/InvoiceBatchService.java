package com.example.billing;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * 請求書バッチ処理サービスクラス。
 */
public class InvoiceBatchService {

    /** インメモリキャッシュ（invoiceId → Invoice） */
    private final Map<String, Invoice> cache = new HashMap<>();

    /** インメモリキャッシュ（clientId → Client） */
    private final Map<String, Client> clientCache = new HashMap<>();

    public InvoiceBatchService() {
    }

    /**
     * 取引先をキャッシュに登録する。
     */
    public void registerClient(Client client) {
        clientCache.put(client.getClientId(), client);
    }

    /**
     * 請求書をキャッシュに追加する。
     */
    public void addInvoice(Invoice invoice) {
        cache.put(invoice.getInvoiceId(), invoice);
    }

    /**
     * キャッシュ内の請求書を一括処理する。
     * データベースは使用しない。
     */
    public int batchInsert() {

        System.out.println(
                "[BATCH] 請求書バッチ登録開始: " + cache.size() + " 件"
        );

        int count = 0;

        for (Invoice inv : cache.values()) {

            System.out.println(
                    "[BATCH] INSERT: " + inv.getInvoiceId()
            );

            count++;
        }

        System.out.println("[BATCH] バッチ登録完了");

        return count;
    }

    /**
     * 未払い（DRAFT）の請求書一覧を印字する。
     */
    public void printUnpaidInvoices(LocalDate baseDate) {

        System.out.println("========== 未払い請求書一覧 ==========");

        for (Invoice inv : cache.values()) {

            if ("DRAFT".equals(inv.getStatus())
                    && !inv.getDueDate().isBefore(baseDate)) {

                Client client = clientCache.get(inv.getClientId());

                String name = client != null
                        ? client.getClientName()
                        : "不明";

                System.out.printf(
                        "%-16s  %-24s  %-12s  %,12d円%n",
                        inv.getInvoiceId(),
                        name,
                        inv.getDueDate(),
                        inv.calcTotalWithTax()
                );
            }
        }
    }

    /**
     * 期限超過請求書一覧を印字する。
     */
    public void printOverdueInvoices(LocalDate baseDate) {

        System.out.println("\n========== 期限超過請求書 ==========");

        for (Invoice inv : cache.values()) {

            if ("DRAFT".equals(inv.getStatus())
                    && inv.getDueDate().isBefore(baseDate)) {

                Client client = clientCache.get(inv.getClientId());

                String clientName = client != null
                        ? client.getClientName()
                        : "不明";

                System.out.printf(
                        "%-16s  %-24s  %-12s  %,12d円  【要督促】%n",
                        inv.getInvoiceId(),
                        clientName,
                        inv.getDueDate(),
                        inv.calcTotalWithTax()
                );
            }
        }
    }

    /**
     * 全請求書の税込合計を返す。
     */
    public int calcGrandTotal() {

        int total = 0;

        for (Invoice inv : cache.values()) {
            total += inv.calcTotalWithTax();
        }

        return total;
    }

    /**
     * 取引先別の請求合計を返す。
     */
    public Map<String, Integer> aggregateByClient() {

        Map<String, Integer> result = new HashMap<>();

        for (Invoice inv : cache.values()) {

            result.put(
                    inv.getClientId(),
                    result.getOrDefault(inv.getClientId(), 0)
                            + inv.calcTotalWithTax()
            );
        }

        return result;
    }
}
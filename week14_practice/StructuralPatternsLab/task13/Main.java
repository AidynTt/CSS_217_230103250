package week14_practice.StructuralPatternsLab.task13;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

class InventoryDTO {
    final String sku;
    final int quantity;

    public InventoryDTO(String sku, int quantity) {
        if (!sku.matches("[A-Z0-9-]{1,10}")) {
            throw new IllegalArgumentException("Invalid SKU");
        }

        if (quantity < 0 || quantity > 99999) {
            throw new IllegalArgumentException("Invalid quantity");
        }

        this.sku = sku;
        this.quantity = quantity;
    }

    public String toJson() {
        return "{\"sku\":\"" + sku +
               "\",\"quantity\":" + quantity + "}";
    }
}

interface ModernInventoryService {
    void updateStock(InventoryDTO item);
    InventoryDTO getStock(String sku);
}

interface LegacyErpSystem {
    void updateRecord(String record);
    String getRecord(String sku);
}

class ModernCRM implements ModernInventoryService {
    private final Map<String, InventoryDTO> inventory =
        new HashMap<>();

    public void updateStock(InventoryDTO item) {
        inventory.put(item.sku, item);

        System.out.println("CRM updated: " + item.toJson());
    }

    public InventoryDTO getStock(String sku) {
        return inventory.get(sku);
    }
}

class LegacyERP implements LegacyErpSystem {
    private final Map<String, String> records =
        new HashMap<>();

    public void updateRecord(String record) {
        String sku = record.substring(0, 10).trim();

        records.put(sku, record);

        System.out.println("ERP updated: [" + record + "]");
    }

    public String getRecord(String sku) {
        return records.get(sku);
    }
}

class TwoWayInventoryAdapter
        implements ModernInventoryService, LegacyErpSystem {

    private final ModernCRM crm;
    private final LegacyERP erp;

    private boolean synchronizing = false;

    public TwoWayInventoryAdapter(ModernCRM crm, LegacyERP erp) {
        this.crm = crm;
        this.erp = erp;
    }

    private String toLegacyRecord(InventoryDTO item) {
        return String.format(
            Locale.ROOT,
            "%-10s%05d",
            item.sku,
            item.quantity
        );
    }

    private InventoryDTO toModernDTO(String record) {
        if (record.length() != 15) {
            throw new IllegalArgumentException(
                "Invalid record length"
            );
        }

        String sku = record.substring(0, 10).trim();

        int quantity = Integer.parseInt(
            record.substring(10, 15)
        );

        return new InventoryDTO(sku, quantity);
    }

    public void updateStock(InventoryDTO item) {
        if (synchronizing) {
            return;
        }

        synchronizing = true;

        try {
            crm.updateStock(item);

            String record = toLegacyRecord(item);

            erp.updateRecord(record);

        } finally {
            synchronizing = false;
        }
    }

    public void updateRecord(String record) {
        if (synchronizing) {
            return;
        }

        synchronizing = true;

        try {
            InventoryDTO item = toModernDTO(record);

            erp.updateRecord(record);

            crm.updateStock(item);

        } finally {
            synchronizing = false;
        }
    }

    public InventoryDTO getStock(String sku) {
        return crm.getStock(sku);
    }

    public String getRecord(String sku) {
        return erp.getRecord(sku);
    }
}

public class Main {
    public static void main(String[] args) {

        TwoWayInventoryAdapter adapter =
            new TwoWayInventoryAdapter(
                new ModernCRM(),
                new LegacyERP()
            );

        ModernInventoryService modern = adapter;
        LegacyErpSystem legacy = adapter;

        System.out.println("=== CRM to ERP ===");

        modern.updateStock(
            new InventoryDTO("SKU-101", 50)
        );

        System.out.println();

        System.out.println("=== ERP to CRM ===");

        String legacyRecord = String.format(
            Locale.ROOT,
            "%-10s%05d",
            "SKU-101",
            120
        );

        legacy.updateRecord(legacyRecord);

        System.out.println();

        System.out.println("=== Final Inventory ===");

        InventoryDTO item = modern.getStock("SKU-101");

        System.out.println("CRM: " + item.toJson());

        System.out.println(
            "ERP: [" + legacy.getRecord("SKU-101") + "]"
        );

        boolean synchronizedStock =
            item.quantity == Integer.parseInt(
                legacy.getRecord("SKU-101").substring(10, 15)
            );

        System.out.println(
            "Synchronization successful: " + synchronizedStock
        );
    }
}
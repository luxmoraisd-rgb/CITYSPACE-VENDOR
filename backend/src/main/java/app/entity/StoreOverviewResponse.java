
package app.entity;

import lombok.Data;

@Data
public class StoreOverviewResponse {

    private String vendorId;
    private String storeName;
    private int totalProducts;
    private int totalCategories;
    private String orderProcessingTime;
    private int daysOpen;

}

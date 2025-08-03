package com.airlinems.model;

public class Carrier {
    private Integer carrierId;
    private String carrierName;
    private Integer disc30, disc60, disc90;
    private Integer bulkDiscount;
    private Integer refund2, refund10, refund20;
    private Integer silverDisc, goldDisc, platinumDisc;

    public Integer getCarrierId() { return carrierId; }
    public void setCarrierId(Integer carrierId) { this.carrierId = carrierId; }

    public String getCarrierName() { return carrierName; }
    public void setCarrierName(String carrierName) { this.carrierName = carrierName; }

    public Integer getDisc30() { return disc30; }
    public void setDisc30(Integer disc30) { this.disc30 = disc30; }

    public Integer getDisc60() { return disc60; }
    public void setDisc60(Integer disc60) { this.disc60 = disc60; }

    public Integer getDisc90() { return disc90; }
    public void setDisc90(Integer disc90) { this.disc90 = disc90; }

    public Integer getBulkDiscount() { return bulkDiscount; }
    public void setBulkDiscount(Integer bulkDiscount) { this.bulkDiscount = bulkDiscount; }

    public Integer getRefund2() { return refund2; }
    public void setRefund2(Integer refund2) { this.refund2 = refund2; }

    public Integer getRefund10() { return refund10; }
    public void setRefund10(Integer refund10) { this.refund10 = refund10; }

    public Integer getRefund20() { return refund20; }
    public void setRefund20(Integer refund20) { this.refund20 = refund20; }

    public Integer getSilverDisc() { return silverDisc; }
    public void setSilverDisc(Integer silverDisc) { this.silverDisc = silverDisc; }

    public Integer getGoldDisc() { return goldDisc; }
    public void setGoldDisc(Integer goldDisc) { this.goldDisc = goldDisc; }

    public Integer getPlatinumDisc() { return platinumDisc; }
    public void setPlatinumDisc(Integer platinumDisc) { this.platinumDisc = platinumDisc; }
}

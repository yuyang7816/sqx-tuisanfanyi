package com.maxd.model;

import java.util.List;

public class JdGoods {

    /**
     * code : 200
     * data : {"list":[{"brandCode":"125969","brandName":"马提尼（MATINI）","categoryInfo":{"cid1":1315,"cid1Name":"服饰内衣","cid2":1342,"cid2Name":"男装","cid3":1349,"cid3Name":"T恤"},"comments":521,"commissionInfo":{"commission":9.8,"commissionShare":10},"couponInfo":{"couponList":[{"bindType":3,"discount":10,"getEndTime":1543589220000,"getStartTime":1542033960000,"link":"http://coupon.jd.com/ilink/couponSendFront/send_index.action?key=dd9466bc678144f29ce4fef256b349e6&roleId=15770907&to=mall.jd.com/index-144475.html","platformType":0,"quota":30,"useEndTime":1543593599000,"useStartTime":1541952000000}]},"goodCommentsShare":100,"imageInfo":{"imageList":[{"url":"http://img14.360buyimg.com/ads/jfs/t25189/117/2637028726/279670/dcc91ccc/5bed847dN6c0e4965.jpg"},{"url":"http://img14.360buyimg.com/ads/jfs/t26731/182/1797118266/329846/e07e5f44/5bed824cNd3fa281a.jpg"},{"url":"http://img14.360buyimg.com/ads/jfs/t29320/240/270303987/294753/758776ca/5bed80d9N19a6677d.jpg"},{"url":"http://img14.360buyimg.com/ads/jfs/t29977/192/278598255/294223/a7d67001/5bed80d5Ne3741d18.jpg"},{"url":"http://img14.360buyimg.com/ads/jfs/t28432/204/263546737/292293/1b827aab/5bed80d4N607364f8.jpg"},{"url":"http://img14.360buyimg.com/ads/jfs/t26395/292/1774707104/301490/e5ef7a81/5bed80d4N7695d487.jpg"}]},"inOrderComm30Days":60.82,"inOrderCount30Days":20,"isHot":1,"isJdSale":0,"materialUrl":"item.jd.com/35250335411.html","owner":"p","pingGouInfo":{"pingouPrice":88,"pingouTmCount":2,"pingouUrl":"https://wq.jd.com/pingou_api/GetAutoTuan?sku_id=35250335411&from=cps"},"planInfo":{"planList":[{"endTime":32472115200000,"planId":1535593346,"planType":1,"startTime":1542038400000}]},"priceInfo":{"price":98},"shopInfo":{"shopId":144475,"shopName":"马提尼旗舰店"},"skuId":35250335411,"skuName":"马提尼长袖T恤男针织衫加绒秋冬韩版修身学生男装潮上衣加厚保暖青少年衣服打底衫 宝蓝色常规（M145款） XL","spuid":35250327467}],"totalCount":2149}
     * msg : 数据获取成功.
     */

    private int code;
    private DataBean data;
    private String msg;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public DataBean getData() {
        return data;
    }

    public void setData(DataBean data) {
        this.data = data;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public static class DataBean {
        /**
         * list : [{"brandCode":"125969","brandName":"马提尼（MATINI）","categoryInfo":{"cid1":1315,"cid1Name":"服饰内衣","cid2":1342,"cid2Name":"男装","cid3":1349,"cid3Name":"T恤"},"comments":521,"commissionInfo":{"commission":9.8,"commissionShare":10},"couponInfo":{"couponList":[{"bindType":3,"discount":10,"getEndTime":1543589220000,"getStartTime":1542033960000,"link":"http://coupon.jd.com/ilink/couponSendFront/send_index.action?key=dd9466bc678144f29ce4fef256b349e6&roleId=15770907&to=mall.jd.com/index-144475.html","platformType":0,"quota":30,"useEndTime":1543593599000,"useStartTime":1541952000000}]},"goodCommentsShare":100,"imageInfo":{"imageList":[{"url":"http://img14.360buyimg.com/ads/jfs/t25189/117/2637028726/279670/dcc91ccc/5bed847dN6c0e4965.jpg"},{"url":"http://img14.360buyimg.com/ads/jfs/t26731/182/1797118266/329846/e07e5f44/5bed824cNd3fa281a.jpg"},{"url":"http://img14.360buyimg.com/ads/jfs/t29320/240/270303987/294753/758776ca/5bed80d9N19a6677d.jpg"},{"url":"http://img14.360buyimg.com/ads/jfs/t29977/192/278598255/294223/a7d67001/5bed80d5Ne3741d18.jpg"},{"url":"http://img14.360buyimg.com/ads/jfs/t28432/204/263546737/292293/1b827aab/5bed80d4N607364f8.jpg"},{"url":"http://img14.360buyimg.com/ads/jfs/t26395/292/1774707104/301490/e5ef7a81/5bed80d4N7695d487.jpg"}]},"inOrderComm30Days":60.82,"inOrderCount30Days":20,"isHot":1,"isJdSale":0,"materialUrl":"item.jd.com/35250335411.html","owner":"p","pingGouInfo":{"pingouPrice":88,"pingouTmCount":2,"pingouUrl":"https://wq.jd.com/pingou_api/GetAutoTuan?sku_id=35250335411&from=cps"},"planInfo":{"planList":[{"endTime":32472115200000,"planId":1535593346,"planType":1,"startTime":1542038400000}]},"priceInfo":{"price":98},"shopInfo":{"shopId":144475,"shopName":"马提尼旗舰店"},"skuId":35250335411,"skuName":"马提尼长袖T恤男针织衫加绒秋冬韩版修身学生男装潮上衣加厚保暖青少年衣服打底衫 宝蓝色常规（M145款） XL","spuid":35250327467}]
         * totalCount : 2149
         */

        private int totalCount;
        private List<ListBean> list;

        public int getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(int totalCount) {
            this.totalCount = totalCount;
        }

        public List<ListBean> getList() {
            return list;
        }

        public void setList(List<ListBean> list) {
            this.list = list;
        }

        public static class ListBean {
            /**
             * brandCode : 125969
             * brandName : 马提尼（MATINI）
             * categoryInfo : {"cid1":1315,"cid1Name":"服饰内衣","cid2":1342,"cid2Name":"男装","cid3":1349,"cid3Name":"T恤"}
             * comments : 521
             * commissionInfo : {"commission":9.8,"commissionShare":10}
             * couponInfo : {"couponList":[{"bindType":3,"discount":10,"getEndTime":1543589220000,"getStartTime":1542033960000,"link":"http://coupon.jd.com/ilink/couponSendFront/send_index.action?key=dd9466bc678144f29ce4fef256b349e6&roleId=15770907&to=mall.jd.com/index-144475.html","platformType":0,"quota":30,"useEndTime":1543593599000,"useStartTime":1541952000000}]}
             * goodCommentsShare : 100
             * imageInfo : {"imageList":[{"url":"http://img14.360buyimg.com/ads/jfs/t25189/117/2637028726/279670/dcc91ccc/5bed847dN6c0e4965.jpg"},{"url":"http://img14.360buyimg.com/ads/jfs/t26731/182/1797118266/329846/e07e5f44/5bed824cNd3fa281a.jpg"},{"url":"http://img14.360buyimg.com/ads/jfs/t29320/240/270303987/294753/758776ca/5bed80d9N19a6677d.jpg"},{"url":"http://img14.360buyimg.com/ads/jfs/t29977/192/278598255/294223/a7d67001/5bed80d5Ne3741d18.jpg"},{"url":"http://img14.360buyimg.com/ads/jfs/t28432/204/263546737/292293/1b827aab/5bed80d4N607364f8.jpg"},{"url":"http://img14.360buyimg.com/ads/jfs/t26395/292/1774707104/301490/e5ef7a81/5bed80d4N7695d487.jpg"}]}
             * inOrderComm30Days : 60.82
             * inOrderCount30Days : 20
             * isHot : 1
             * isJdSale : 0
             * materialUrl : item.jd.com/35250335411.html
             * owner : p
             * pingGouInfo : {"pingouPrice":88,"pingouTmCount":2,"pingouUrl":"https://wq.jd.com/pingou_api/GetAutoTuan?sku_id=35250335411&from=cps"}
             * planInfo : {"planList":[{"endTime":32472115200000,"planId":1535593346,"planType":1,"startTime":1542038400000}]}
             * priceInfo : {"price":98}
             * shopInfo : {"shopId":144475,"shopName":"马提尼旗舰店"}
             * skuId : 35250335411
             * skuName : 马提尼长袖T恤男针织衫加绒秋冬韩版修身学生男装潮上衣加厚保暖青少年衣服打底衫 宝蓝色常规（M145款） XL
             * spuid : 35250327467
             */

            private String brandCode;
            private String brandName;
            private CategoryInfoBean categoryInfo;
            private int comments;
            private CommissionInfoBean commissionInfo;
            private CouponInfoBean couponInfo;
            private int goodCommentsShare;
            private ImageInfoBean imageInfo;
            private double inOrderComm30Days;
            private int inOrderCount30Days;
            private int isHot;
            private int isJdSale;
            private String materialUrl;
            private String owner;
            private PingGouInfoBean pingGouInfo;
            private PlanInfoBean planInfo;
            private PriceInfoBean priceInfo;
            private ShopInfoBean shopInfo;
            private long skuId;
            private String skuName;
            private long spuid;

            public String getBrandCode() {
                return brandCode;
            }

            public void setBrandCode(String brandCode) {
                this.brandCode = brandCode;
            }

            public String getBrandName() {
                return brandName;
            }

            public void setBrandName(String brandName) {
                this.brandName = brandName;
            }

            public CategoryInfoBean getCategoryInfo() {
                return categoryInfo;
            }

            public void setCategoryInfo(CategoryInfoBean categoryInfo) {
                this.categoryInfo = categoryInfo;
            }

            public int getComments() {
                return comments;
            }

            public void setComments(int comments) {
                this.comments = comments;
            }

            public CommissionInfoBean getCommissionInfo() {
                return commissionInfo;
            }

            public void setCommissionInfo(CommissionInfoBean commissionInfo) {
                this.commissionInfo = commissionInfo;
            }

            public CouponInfoBean getCouponInfo() {
                return couponInfo;
            }

            public void setCouponInfo(CouponInfoBean couponInfo) {
                this.couponInfo = couponInfo;
            }

            public int getGoodCommentsShare() {
                return goodCommentsShare;
            }

            public void setGoodCommentsShare(int goodCommentsShare) {
                this.goodCommentsShare = goodCommentsShare;
            }

            public ImageInfoBean getImageInfo() {
                return imageInfo;
            }

            public void setImageInfo(ImageInfoBean imageInfo) {
                this.imageInfo = imageInfo;
            }

            public double getInOrderComm30Days() {
                return inOrderComm30Days;
            }

            public void setInOrderComm30Days(double inOrderComm30Days) {
                this.inOrderComm30Days = inOrderComm30Days;
            }

            public int getInOrderCount30Days() {
                return inOrderCount30Days;
            }

            public void setInOrderCount30Days(int inOrderCount30Days) {
                this.inOrderCount30Days = inOrderCount30Days;
            }

            public int getIsHot() {
                return isHot;
            }

            public void setIsHot(int isHot) {
                this.isHot = isHot;
            }

            public int getIsJdSale() {
                return isJdSale;
            }

            public void setIsJdSale(int isJdSale) {
                this.isJdSale = isJdSale;
            }

            public String getMaterialUrl() {
                return materialUrl;
            }

            public void setMaterialUrl(String materialUrl) {
                this.materialUrl = materialUrl;
            }

            public String getOwner() {
                return owner;
            }

            public void setOwner(String owner) {
                this.owner = owner;
            }

            public PingGouInfoBean getPingGouInfo() {
                return pingGouInfo;
            }

            public void setPingGouInfo(PingGouInfoBean pingGouInfo) {
                this.pingGouInfo = pingGouInfo;
            }

            public PlanInfoBean getPlanInfo() {
                return planInfo;
            }

            public void setPlanInfo(PlanInfoBean planInfo) {
                this.planInfo = planInfo;
            }

            public PriceInfoBean getPriceInfo() {
                return priceInfo;
            }

            public void setPriceInfo(PriceInfoBean priceInfo) {
                this.priceInfo = priceInfo;
            }

            public ShopInfoBean getShopInfo() {
                return shopInfo;
            }

            public void setShopInfo(ShopInfoBean shopInfo) {
                this.shopInfo = shopInfo;
            }

            public long getSkuId() {
                return skuId;
            }

            public void setSkuId(long skuId) {
                this.skuId = skuId;
            }

            public String getSkuName() {
                return skuName;
            }

            public void setSkuName(String skuName) {
                this.skuName = skuName;
            }

            public long getSpuid() {
                return spuid;
            }

            public void setSpuid(long spuid) {
                this.spuid = spuid;
            }

            public static class CategoryInfoBean {
                /**
                 * cid1 : 1315
                 * cid1Name : 服饰内衣
                 * cid2 : 1342
                 * cid2Name : 男装
                 * cid3 : 1349
                 * cid3Name : T恤
                 */

                private int cid1;
                private String cid1Name;
                private int cid2;
                private String cid2Name;
                private int cid3;
                private String cid3Name;

                public int getCid1() {
                    return cid1;
                }

                public void setCid1(int cid1) {
                    this.cid1 = cid1;
                }

                public String getCid1Name() {
                    return cid1Name;
                }

                public void setCid1Name(String cid1Name) {
                    this.cid1Name = cid1Name;
                }

                public int getCid2() {
                    return cid2;
                }

                public void setCid2(int cid2) {
                    this.cid2 = cid2;
                }

                public String getCid2Name() {
                    return cid2Name;
                }

                public void setCid2Name(String cid2Name) {
                    this.cid2Name = cid2Name;
                }

                public int getCid3() {
                    return cid3;
                }

                public void setCid3(int cid3) {
                    this.cid3 = cid3;
                }

                public String getCid3Name() {
                    return cid3Name;
                }

                public void setCid3Name(String cid3Name) {
                    this.cid3Name = cid3Name;
                }
            }

            public static class CommissionInfoBean {
                /**
                 * commission : 9.8
                 * commissionShare : 10
                 */

                private double commission;
                private int commissionShare;

                public double getCommission() {
                    return commission;
                }

                public void setCommission(double commission) {
                    this.commission = commission;
                }

                public int getCommissionShare() {
                    return commissionShare;
                }

                public void setCommissionShare(int commissionShare) {
                    this.commissionShare = commissionShare;
                }
            }

            public static class CouponInfoBean {
                private List<CouponListBean> couponList;

                public List<CouponListBean> getCouponList() {
                    return couponList;
                }

                public void setCouponList(List<CouponListBean> couponList) {
                    this.couponList = couponList;
                }

                public static class CouponListBean {
                    /**
                     * bindType : 3
                     * discount : 10
                     * getEndTime : 1543589220000
                     * getStartTime : 1542033960000
                     * link : http://coupon.jd.com/ilink/couponSendFront/send_index.action?key=dd9466bc678144f29ce4fef256b349e6&roleId=15770907&to=mall.jd.com/index-144475.html
                     * platformType : 0
                     * quota : 30
                     * useEndTime : 1543593599000
                     * useStartTime : 1541952000000
                     */

                    private int bindType;
                    private int discount;
                    private long getEndTime;
                    private long getStartTime;
                    private String link;
                    private int platformType;
                    private int quota;
                    private long useEndTime;
                    private long useStartTime;

                    public int getBindType() {
                        return bindType;
                    }

                    public void setBindType(int bindType) {
                        this.bindType = bindType;
                    }

                    public int getDiscount() {
                        return discount;
                    }

                    public void setDiscount(int discount) {
                        this.discount = discount;
                    }

                    public long getGetEndTime() {
                        return getEndTime;
                    }

                    public void setGetEndTime(long getEndTime) {
                        this.getEndTime = getEndTime;
                    }

                    public long getGetStartTime() {
                        return getStartTime;
                    }

                    public void setGetStartTime(long getStartTime) {
                        this.getStartTime = getStartTime;
                    }

                    public String getLink() {
                        return link;
                    }

                    public void setLink(String link) {
                        this.link = link;
                    }

                    public int getPlatformType() {
                        return platformType;
                    }

                    public void setPlatformType(int platformType) {
                        this.platformType = platformType;
                    }

                    public int getQuota() {
                        return quota;
                    }

                    public void setQuota(int quota) {
                        this.quota = quota;
                    }

                    public long getUseEndTime() {
                        return useEndTime;
                    }

                    public void setUseEndTime(long useEndTime) {
                        this.useEndTime = useEndTime;
                    }

                    public long getUseStartTime() {
                        return useStartTime;
                    }

                    public void setUseStartTime(long useStartTime) {
                        this.useStartTime = useStartTime;
                    }
                }
            }

            public static class ImageInfoBean {
                private List<ImageListBean> imageList;

                public List<ImageListBean> getImageList() {
                    return imageList;
                }

                public void setImageList(List<ImageListBean> imageList) {
                    this.imageList = imageList;
                }

                public static class ImageListBean {
                    /**
                     * url : http://img14.360buyimg.com/ads/jfs/t25189/117/2637028726/279670/dcc91ccc/5bed847dN6c0e4965.jpg
                     */

                    private String url;

                    public String getUrl() {
                        return url;
                    }

                    public void setUrl(String url) {
                        this.url = url;
                    }
                }
            }

            public static class PingGouInfoBean {
                /**
                 * pingouPrice : 88
                 * pingouTmCount : 2
                 * pingouUrl : https://wq.jd.com/pingou_api/GetAutoTuan?sku_id=35250335411&from=cps
                 */

                private int pingouPrice;
                private int pingouTmCount;
                private String pingouUrl;

                public int getPingouPrice() {
                    return pingouPrice;
                }

                public void setPingouPrice(int pingouPrice) {
                    this.pingouPrice = pingouPrice;
                }

                public int getPingouTmCount() {
                    return pingouTmCount;
                }

                public void setPingouTmCount(int pingouTmCount) {
                    this.pingouTmCount = pingouTmCount;
                }

                public String getPingouUrl() {
                    return pingouUrl;
                }

                public void setPingouUrl(String pingouUrl) {
                    this.pingouUrl = pingouUrl;
                }
            }

            public static class PlanInfoBean {
                private List<PlanListBean> planList;

                public List<PlanListBean> getPlanList() {
                    return planList;
                }

                public void setPlanList(List<PlanListBean> planList) {
                    this.planList = planList;
                }

                public static class PlanListBean {
                    /**
                     * endTime : 32472115200000
                     * planId : 1535593346
                     * planType : 1
                     * startTime : 1542038400000
                     */

                    private long endTime;
                    private int planId;
                    private int planType;
                    private long startTime;

                    public long getEndTime() {
                        return endTime;
                    }

                    public void setEndTime(long endTime) {
                        this.endTime = endTime;
                    }

                    public int getPlanId() {
                        return planId;
                    }

                    public void setPlanId(int planId) {
                        this.planId = planId;
                    }

                    public int getPlanType() {
                        return planType;
                    }

                    public void setPlanType(int planType) {
                        this.planType = planType;
                    }

                    public long getStartTime() {
                        return startTime;
                    }

                    public void setStartTime(long startTime) {
                        this.startTime = startTime;
                    }
                }
            }

            public static class PriceInfoBean {
                /**
                 * price : 98
                 */

                private int price;

                public int getPrice() {
                    return price;
                }

                public void setPrice(int price) {
                    this.price = price;
                }
            }

            public static class ShopInfoBean {
                /**
                 * shopId : 144475
                 * shopName : 马提尼旗舰店
                 */

                private int shopId;
                private String shopName;

                public int getShopId() {
                    return shopId;
                }

                public void setShopId(int shopId) {
                    this.shopId = shopId;
                }

                public String getShopName() {
                    return shopName;
                }

                public void setShopName(String shopName) {
                    this.shopName = shopName;
                }
            }
        }
    }
}

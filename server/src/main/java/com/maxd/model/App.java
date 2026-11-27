package com.maxd.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * 广告位
 */
@Entity
public class App implements Serializable {
    @Id()
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column
    private String createAt;
    @Column
    private String androidWgtUrl;
    @Column
    private String iosWgtUrl;
    @Column
    private String wgtUrl;
    @Column
    private String version;
    @Column
    private String method;
    @Column
    private String des;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCreateAt() {
        return createAt;
    }

    public void setCreateAt(String createAt) {
        this.createAt = createAt;
    }

    public String getAndroidWgtUrl() {
        return androidWgtUrl;
    }

    public void setAndroidWgtUrl(String androidWgtUrl) {
        this.androidWgtUrl = androidWgtUrl;
    }

    public String getIosWgtUrl() {
        return iosWgtUrl;
    }

    public void setIosWgtUrl(String iosWgtUrl) {
        this.iosWgtUrl = iosWgtUrl;
    }

    public String getWgtUrl() {
        return wgtUrl;
    }

    public void setWgtUrl(String wgtUrl) {
        this.wgtUrl = wgtUrl;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getDes() {
        return des;
    }

    public void setDes(String des) {
        this.des = des;
    }
}


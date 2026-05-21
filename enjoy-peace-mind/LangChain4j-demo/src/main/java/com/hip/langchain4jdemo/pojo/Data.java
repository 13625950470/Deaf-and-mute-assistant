package com.hip.langchain4jdemo.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 数据表
 * @TableName data
 */
@TableName(value ="data")
public class Data implements Serializable {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 温度
     */
    private BigDecimal temperature;

    /**
     * 湿度
     */
    private BigDecimal humidity;

    /**
     * 亮度
     */
    private BigDecimal luminance;

    /**
     * 设备MAC地址
     */
    private String macaddress;

    /**
     * 纬度
     */
    private Double lat;

    /**
     * 北/南
     */
    private String n;

    /**
     * 经度
     */
    private Double lon;

    /**
     * 东/西
     */
    private String e;

    /**
     * 速度
     */
    private Double spd;

    /**
     * 航向
     */
    private String cog;

    /**
     * 电池电压
     */
    private BigDecimal batV;

    /**
     * UTC时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime utcdate;


    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    public Data() {
    }

    public Data(Integer id, BigDecimal temperature, BigDecimal humidity, BigDecimal luminance, String macaddress, Double lat, String n, Double lon, String e, Double spd, String cog, BigDecimal batV, LocalDateTime utcdate) {
        this.id = id;
        this.temperature = temperature;
        this.humidity = humidity;
        this.luminance = luminance;
        this.macaddress = macaddress;
        this.lat = lat;
        this.n = n;
        this.lon = lon;
        this.e = e;
        this.spd = spd;
        this.cog = cog;
        this.batV = batV;
        this.utcdate = utcdate;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public BigDecimal getTemperature() {
        return temperature;
    }

    public void setTemperature(BigDecimal temperature) {
        this.temperature = temperature;
    }

    public BigDecimal getHumidity() {
        return humidity;
    }

    public void setHumidity(BigDecimal humidity) {
        this.humidity = humidity;
    }

    public BigDecimal getLuminance() {
        return luminance;
    }

    public void setLuminance(BigDecimal luminance) {
        this.luminance = luminance;
    }

    public String getMacaddress() {
        return macaddress;
    }

    public void setMacaddress(String macaddress) {
        this.macaddress = macaddress;
    }

    public Double getLat() {
        return lat;
    }

    public void setLat(Double lat) {
        this.lat = lat;
    }

    public String getN() {
        return n;
    }

    public void setN(String n) {
        this.n = n;
    }

    public Double getLon() {
        return lon;
    }

    public void setLon(Double lon) {
        this.lon = lon;
    }

    public String getE() {
        return e;
    }

    public void setE(String e) {
        this.e = e;
    }

    public Double getSpd() {
        return spd;
    }

    public void setSpd(Double spd) {
        this.spd = spd;
    }

    public String getCog() {
        return cog;
    }

    public void setCog(String cog) {
        this.cog = cog;
    }

    public BigDecimal getBatV() {
        return batV;
    }

    public void setBatV(BigDecimal batV) {
        this.batV = batV;
    }

    public LocalDateTime getUtcdate() {
        return utcdate;
    }

    public void setUtcdate(LocalDateTime utcdate) {
        this.utcdate = utcdate;
    }

}
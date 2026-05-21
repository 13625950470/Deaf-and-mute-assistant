package com.hip.langchain4jdemo.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class TimeUtil {
    public static Date utcToDate(Date utc) throws ParseException {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        if (utc == null)
            return null;
        System.out.println("front:" + format.format(utc)); //显示输入的日期
        Calendar cal = Calendar.getInstance();
        cal.setTime(utc);
        cal.add(Calendar.HOUR, 8);// 24小时制
        utc = cal.getTime();
        System.out.println("after:" + format.format(utc));  //显示更新后的日期
        return utc;
    }
}

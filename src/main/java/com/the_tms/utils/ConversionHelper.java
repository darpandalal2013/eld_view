package com.the_tms.utils;

import androidx.annotation.NonNull;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.regex.Pattern;

/**
 * Created by Bhargav on 9/26/2017.
 */

public class ConversionHelper {


//            //requires API 19
//        byte[] b = s3.getBytes(StandardCharsets.US_ASCII);
//
//        int []m=new int[6];
//        int sum=0;
//        for(int i=0;i < b.length;i++){
//            m[i]=b[i]-48;
//            System.out.println("val = " +m[i]);
//            sum+=m[i];
//        }
//        System.out.println("val sum = " +sum);
public static HashMap<String,Integer> v=new HashMap<>();
 public static   HashMap<Integer,Integer> m=new HashMap<>();
    @NonNull
    static public String rotateString(String input, int times) {
        StringBuilder sb = new StringBuilder();
        int len = input.length();

        for (int i = 0; i < len; i++) {
            if (i < times)
                sb.append(input.charAt(i));
            else
                sb.insert(i-times, input.charAt(i));
        }

        return sb.toString();
    }


    public static long toAscii(String []ar){
        ArrayList list=new ArrayList();
        String ascString = null;
        long asciiInt;
        long sum=0;
        for (int i = 0; i < ar.length; i++){

            ar[i] = ar[i].replace(".","0");
            ar[i] = ar[i].replace("_","0");
            ar[i] = ar[i].replace("-","0");
            ar[i] = ar[i].replace(" ","0");
            ar[i] = ar[i].replace("/","0");
             ar[i] = ar[i].replace("@","0");
            ar[i] = ar[i].replace("","0");

            if(ar[i].length()>1) {
                for (int j = 0; j < ar[i].length(); j++) {
                    list.add(((int)ar[i].charAt(j))-48);
                }
            }else {
                list.add(((int)ar[i].charAt(0))-48);
            }
            // char c = s.charAt(i);
        }
        System.out.println("csv list  = " + list);
        for (int i = 0; i < list.size(); i++) {
            Integer m=(Integer)(list.get(i));
            sum=sum+m;
        }

        System.out.println("csv sum  = " + sum);

        return sum;

    }



    public static String  getLineDataCheckValue(String s){

        String linedatachk="";
        long summation=0;
        String []myar=s.split(Pattern.quote(","));

        summation=toAscii(myar);

     //convert sum to binary and take lower byte value 8byte
        String lowerBinaryString = String.format("%8s", Integer.toBinaryString((int) (summation & 0xFF))).replace(' ', '0');
        //rotate binary 3 circular shift
      String rotatedNum=rotateString(lowerBinaryString,3);
        //convert binary string to deciaml and then resultstring x-or with deciaml 150 and convert that to Hex
        long finalNum=Long.parseLong(rotatedNum,2);

        String lineDatacheckValue=Long.toHexString((finalNum ^ 150)).toUpperCase();



        if(lineDatacheckValue.trim().length()==1){
            linedatachk="0"+lineDatacheckValue.trim();
        }else{
            linedatachk=lineDatacheckValue;
        }

        return linedatachk;
    }


    public static String  getEventDataCheckValue(String s){

        String eventdatachk="";
        long summation=0;
        String []myar=s.split(Pattern.quote(","));

        summation=toAscii(myar);


        //convert sum to binary and take lower byte value 8byte
        String lowerBinaryString = String.format("%8s", Integer.toBinaryString((int) (summation & 0xFF))).replace(' ', '0');
        //rotate binary 3 circular shift
        String rotatedNum=rotateString(lowerBinaryString,3);
        //convert binary string to deciaml and then resultstring x-or with deciaml 195 and convert that to Hex
        long finalNum=Long.parseLong(rotatedNum,2);

        String eventDatacheckValue=Long.toHexString((finalNum ^ 195)).toUpperCase();
        //String FinaleventDatacheckValue=eventDatacheckValue.toUpperCase();

        if(eventDatacheckValue.trim().length()==1){
            eventdatachk="0"+eventDatacheckValue.trim();
        }else{
            eventdatachk=eventDatacheckValue;
        }
        return eventdatachk;
    }


    public static String FileDataCheckValue(ArrayList<String> datalist){
        //data is in hex.Convert it into decimal

        Log.e("TAG","data list"+datalist);
        ArrayList<Long> decimalDatalist=new ArrayList();
        for (int i = 0; i < datalist.size(); i++) {
            Long num=Long.parseLong(datalist.get(i),16);
            decimalDatalist.add(num);
        }

        //sum all numbers
        long total=0;

        for (int i = 0; i < decimalDatalist.size(); i++) {

           total=total+decimalDatalist.get(i);
        }
        //convert sum to binary and take lower byte value 8byte
        String lowerBinaryStringdata = String.format("%16s", Long.toBinaryString((total))).replace(' ', '0');
        //rotate binary 3 circular shift
        String  leftSegment=lowerBinaryStringdata.substring(0,8);
        String  rightment=lowerBinaryStringdata.substring(8,16);
        //  rotate lower 8bits  //rotetate higher 8 bits and append both //divide string and do operation
        String rightseg=rotateString(rightment,3);
        String leftseg=rotateString(leftSegment,3);
        String combinedsegment=leftseg.concat(rightseg);
        //convert sum to binary and take lower byte value 8byte
        long finalNum=Long.parseLong(combinedsegment,2);
        // x or with  38556 (decimal)
        String filedataCheckVal=Long.toHexString((finalNum ^ 38556)).toUpperCase();
//String FinalfiledataCheckVal=filedataCheckVal.toUpperCase();

        if(filedataCheckVal.length() == 4)
        {

            return filedataCheckVal;
        }else {
            	String my=  String.format("%0"+ (4 - filedataCheckVal.length() )+"d%s",0 ,filedataCheckVal);


            return my;


        }

    }




    public static String getVinValidationDigitCheck(String vin){
//table for digit check


        v.put("A",1);
        v.put("J",1);
        v.put("B",2);
        v.put("K",2);
        v.put("S",2);
        v.put("C",3);
        v.put("L",3);
        v.put("T",3);
        v.put("D",4);
        v.put("M",4);
        v.put("U",4);
        v.put("E",5);
        v.put("N",5);
        v.put("V",5);
        v.put("F",6);
        v.put("W",6);
        v.put("G",7);
        v.put("P",7);
        v.put("X",7);
        v.put("H",8);
        v.put("Y",8);
        v.put("R",9);
        v.put("Z",9);
        ///////////////////table for multiplication
        m.put(0,8);
        m.put(1,7);
        m.put(2,6);
        m.put(3,5);
        m.put(4,4);
        m.put(5,3);
        m.put(6,2);
        m.put(7,10);
        m.put(8,0);
        m.put(9,9);
        m.put(10,8);
        m.put(11,7);
        m.put(12,6);
        m.put(13,5);
        m.put(14,4);
        m.put(15,3);
        m.put(16,2);

        ArrayList al=new ArrayList();
        char[]arr=vin.toCharArray();
        for (int i = 0; i < arr.length; i++) {
            if(Character.isDigit(arr[i])) {
                al.add(arr[i]);
            }else {
                al.add(v.get(String.valueOf(arr[i])));
            }
        }
        long totalSum=0;
        ArrayList flist=new ArrayList();
        for (int i = 0; i < al.size(); i++) {

            int prevNum= Integer.parseInt(String.valueOf(al.get(i)));
            //System.out.println("  prevNum ="+prevNum);
            int k=prevNum *(Integer.valueOf((m.get(i))));
            //System.out.println("  k ="+k);
            totalSum=totalSum+k;
            flist.add(k);

        }
        System.out.println("  l ="+al);
        System.out.println("  m ="+m.values());
        System.out.println("  f ="+flist);

        //divide by 11 take remainder
        int remainder=(int) (totalSum % 11);
        // check and replace that remainder with 9 th position of char in string .
        // for 0-9 : value
        // for 10 : X
        String newVin="";
        if(remainder >= 10){
            newVin = vin.substring(0,8)+"X"+vin.substring(9);
        }else{
            newVin = vin.substring(0,8)+remainder+vin.substring(9);
        }

        System.out.println(vin);
        System.out.println(newVin);
        return newVin;
    }



}

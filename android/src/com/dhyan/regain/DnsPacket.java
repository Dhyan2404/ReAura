package com.dhyan.regain.v4;
import java.util.*;
/** Small IPv4/UDP DNS codec. The VPN routes only its synthetic DNS address. */
final class DnsPacket {
 static int u16(byte[] b,int n){return (b[n]&255)*256+(b[n+1]&255);}static void put16(byte[] b,int n,int v){b[n]=(byte)(v>>>8);b[n+1]=(byte)v;}
 static byte[] query(byte[] p,int n){if(n<40||(p[0]>>>4&15)!=4)return null;int h=(p[0]&15)*4;if(h<20||n<h+20||p[9]!=17||(u16(p,6)&0x3fff)!=0||u16(p,h+2)!=53)return null;int length=u16(p,h+4);if(length<20||h+length>n||u16(p,2)>n)return null;return Arrays.copyOfRange(p,h+8,h+length);}
 static String host(byte[] dns){if(dns.length<12||u16(dns,4)!=1)return "";StringBuilder s=new StringBuilder();int n=12;while(n<dns.length){int len=dns[n++]&255;if(len==0)return s.toString().toLowerCase(Locale.US);if(len>63||n+len>dns.length||s.length()>253)return "";if(s.length()>0)s.append('.');for(int i=0;i<len;i++){int c=dns[n++]&255;if(c<33||c>126)return "";s.append((char)c);}}return "";}
 static byte[] denied(byte[] q,int code){byte[] r=q.clone();r[2]=(byte)((q[2]&1)|0x80);r[3]=(byte)(0x80|code);for(int i=6;i<12;i++)r[i]=0; // Only keep the question; remove EDNS additional records.
 int n=12;while(n<r.length&&(r[n]&255)!=0){int len=r[n]&255;if(len>63||n+len+1>=r.length)return r;n+=len+1;}n+=5;return Arrays.copyOf(r,Math.min(n,r.length));}
 static boolean matches(String host,String rule){return !rule.isEmpty()&&(host.equals(rule)||host.endsWith("."+rule));}
 static int skipName(byte[] dns,int n){int guard=0;while(n<dns.length&&guard++<128){int len=dns[n++]&255;if(len==0)return n;if((len&192)==192)return n<dns.length?n+1:-1;if(len>63||n+len>dns.length)return -1;n+=len;}return -1;}
 static boolean filtered(byte[] dns){try{int pos=12,questions=u16(dns,4),answers=u16(dns,6);if(questions>8||answers>256)return false;for(int i=0;i<questions;i++){pos=skipName(dns,pos);if(pos<0)return false;pos+=4;}for(int i=0;i<answers;i++){pos=skipName(dns,pos);if(pos<0||pos+10>dns.length)return false;int type=u16(dns,pos),len=u16(dns,pos+8);pos+=10;if(pos+len>dns.length)return false;if(type==1&&len==4||type==28&&len==16){boolean zero=true;for(int k=0;k<len;k++)zero&=dns[pos+k]==0;if(zero)return true;}pos+=len;}return false;}catch(Exception e){return false;}}
 static byte[] reply(byte[] request,byte[] dns){int ihl=(request[0]&15)*4;byte[] out=new byte[28+dns.length];out[0]=0x45;put16(out,2,out.length);out[8]=64;out[9]=17;System.arraycopy(request,16,out,12,4);System.arraycopy(request,12,out,16,4);put16(out,20,53);put16(out,22,u16(request,ihl));put16(out,24,8+dns.length);System.arraycopy(dns,0,out,28,dns.length);long sum=0;for(int i=0;i<20;i+=2)sum+=u16(out,i);while(sum>>16!=0)sum=(sum&65535)+(sum>>16);put16(out,10,(int)~sum);return out;}
}

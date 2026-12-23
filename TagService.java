package com.orangelion.nfc;
import android.nfc.cardemulation.HostApduService; import android.os.Bundle; import android.nfc.NdefRecord; import android.nfc.NdefMessage; import java.util.Arrays;
public class TagService extends HostApduService {
 int file=0; boolean selected=false; byte[] ndef;
 static final byte[] AID={(byte)0xD2,0x76,0,0,(byte)0x85,1,1};
 static final byte[] CC={0,15,0x20,0,59,0,52,4,6,(byte)0xE1,4,1,0,0,(byte)0xFF};
 byte[] sw(int n){return new byte[]{(byte)(n>>8),(byte)n};}
 byte[] ok(byte[] b){byte[] r=Arrays.copyOf(b,b.length+2);r[b.length]=(byte)0x90;return r;}
 public byte[] processCommandApdu(byte[] a, Bundle e){if(!getSharedPreferences("tag",0).getBoolean("active",false))return sw(0x6985); if(a==null||a.length<4)return sw(0x6700); int ins=a[1]&255,p1=a[2]&255,p2=a[3]&255; if(a[0]!=0)return sw(0x6E00);
 if(ins==0xA4){if(a.length<5)return sw(0x6700);int len=a[4]&255;if(a.length<5+len)return sw(0x6700);byte[] d=Arrays.copyOfRange(a,5,5+len); if(p1==4&&Arrays.equals(d,AID)){selected=true;file=0;byte[] msg=new NdefMessage(NdefRecord.createUri(getSharedPreferences("tag",0).getString("url","https://example.com"))).toByteArray();ndef=new byte[msg.length+2];ndef[0]=(byte)(msg.length>>8);ndef[1]=(byte)msg.length;System.arraycopy(msg,0,ndef,2,msg.length);return sw(0x9000);} if(selected&&p1==0&&len==2){int f=((d[0]&255)<<8)|(d[1]&255);if(f==0xE103||f==0xE104){file=f;return sw(0x9000);}}return sw(0x6A82);}
 if(ins==0xB0){if(!selected||file==0)return sw(0x6986);if(a.length!=5)return sw(0x6700);byte[] d=file==0xE103?CC:ndef;int offset=(p1<<8)|p2,n=a[4]&255;if(n==0)n=256;if(offset>=d.length)return sw(0x6B00);return ok(Arrays.copyOfRange(d,offset,Math.min(offset+n,d.length)));}return sw(0x6D00);}
 public void onDeactivated(int reason){selected=false;file=0;ndef=null;}
}

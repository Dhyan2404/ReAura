using System;using System.IO;using System.Media;
namespace RegainDhyan {
sealed class AmbientSound:IDisposable {
 SoundPlayer player;MemoryStream stream;public string Type="";
 public void Stop(){if(player!=null){player.Stop();player.Dispose();player=null;}if(stream!=null){stream.Dispose();stream=null;}Type="";}
 public void Play(string type){Stop();const int rate=22050,count=rate*12;var samples=new short[count];var random=new Random();double last=0,pink=0;for(int i=0;i<count;i++){double white=random.NextDouble()*2-1,sample=white;if(type=="brown"||type=="ocean"){last=(last+.02*white)/1.02;sample=last*3.5;}if(type=="pink"){pink=.97*pink+.12*white;sample=pink*2;}if(type=="rain")sample=white*.36+(random.NextDouble()>.999?white*.4:0);double wave=type=="ocean"?.65+.35*Math.Sin(i/(double)rate*Math.PI/3):1;samples[i]=(short)(Math.Max(-1,Math.Min(1,sample))*.18*32767*wave);}for(int i=0;i<512;i++){double blend=i/511.0;samples[count-512+i]=(short)(samples[count-512+i]*(1-blend)+samples[i]*blend);}stream=new MemoryStream();using(var w=new BinaryWriter(stream,System.Text.Encoding.UTF8,true)){w.Write(System.Text.Encoding.ASCII.GetBytes("RIFF"));w.Write(36+count*2);w.Write(System.Text.Encoding.ASCII.GetBytes("WAVEfmt "));w.Write(16);w.Write((short)1);w.Write((short)1);w.Write(rate);w.Write(rate*2);w.Write((short)2);w.Write((short)16);w.Write(System.Text.Encoding.ASCII.GetBytes("data"));w.Write(count*2);foreach(short sample in samples)w.Write(sample);}stream.Position=0;player=new SoundPlayer(stream);player.Load();player.PlayLooping();Type=type;}
 public void Dispose(){Stop();}
}
}

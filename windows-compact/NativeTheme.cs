using System;using System.Drawing;using System.Drawing.Drawing2D;using System.Windows.Forms;
namespace RegainDhyan {
static class NativeTheme {
 public static readonly Color Ink=Color.FromArgb(247,245,255),Muted=Color.FromArgb(189,181,207),Violet=Color.FromArgb(213,204,243),Lime=Color.FromArgb(186,244,135),Ground=Color.FromArgb(9,21,34),Line=Color.FromArgb(70,59,88);
 public static GraphicsPath Round(RectangleF r,float radius){var p=new GraphicsPath();float d=Math.Min(radius*2,Math.Min(r.Width,r.Height));p.AddArc(r.X,r.Y,d,d,180,90);p.AddArc(r.Right-d,r.Y,d,d,270,90);p.AddArc(r.Right-d,r.Bottom-d,d,d,0,90);p.AddArc(r.X,r.Bottom-d,d,d,90,90);p.CloseFigure();return p;}
 public static void Icon(Graphics g,string kind,Rectangle r,Color color){g.SmoothingMode=SmoothingMode.AntiAlias;var old=g.Save();g.TranslateTransform(r.X,r.Y);g.ScaleTransform(r.Width/24f,r.Height/24f);using(var p=new Pen(color,1.7f)){p.StartCap=p.EndCap=LineCap.Round;p.LineJoin=LineJoin.Round;
  if(kind=="Today"){g.DrawEllipse(p,4,4,16,16);g.DrawLine(p,12,8,12,12);g.DrawLine(p,12,12,16,14);}
  else if(kind=="Planner"){using(var path=Round(new RectangleF(3,5,18,16),3))g.DrawPath(p,path);g.DrawLine(p,3,10,21,10);g.DrawLine(p,8,3,8,7);g.DrawLine(p,16,3,16,7);g.DrawLine(p,8,15,15,15);}
  else if(kind=="Activity"){g.DrawLine(p,5,20,5,13);g.DrawLine(p,12,20,12,4);g.DrawLine(p,19,20,19,9);}
  else if(kind=="Medals"){g.DrawEllipse(p,6,8,12,12);g.DrawLines(p,new[]{new Point(6,3),new Point(8,9),new Point(12,8),new Point(16,9),new Point(18,3)});g.DrawLine(p,12,12,12,16);}
  else if(kind=="Devices"){using(var path=Round(new RectangleF(7,2,10,20),2))g.DrawPath(p,path);g.DrawLine(p,11,18,13,18);}
  else {g.DrawLine(p,3,7,21,7);g.DrawLine(p,3,17,21,17);g.DrawEllipse(p,6,4,6,6);g.DrawEllipse(p,13,14,6,6);}
 }g.Restore(old);}
}
class SilkCard:FlowLayoutPanel {
 public SilkCard(){DoubleBuffered=true;FlowDirection=FlowDirection.TopDown;WrapContents=false;AutoSize=true;Padding=new Padding(24);Margin=new Padding(0,0,0,18);BackColor=Color.White;}
 protected override void OnSizeChanged(EventArgs e){base.OnSizeChanged(e);if(Width<2||Height<2)return;using(var path=NativeTheme.Round(new RectangleF(0,0,Width,Height),24)){var old=Region;Region=new Region(path);if(old!=null)old.Dispose();}}
 protected override void OnPaint(PaintEventArgs e){base.OnPaint(e);e.Graphics.SmoothingMode=SmoothingMode.AntiAlias;using(var path=NativeTheme.Round(new RectangleF(.7f,.7f,Width-1.4f,Height-1.4f),23))using(var p=new Pen(NativeTheme.Line))e.Graphics.DrawPath(p,path);}
}
class SilkButton:Button {
 public bool Primary,Selected,Navigation;public string Glyph="";float hover;readonly Timer motion=new Timer{Interval=16};
 public SilkButton(){SetStyle(ControlStyles.UserPaint|ControlStyles.AllPaintingInWmPaint|ControlStyles.OptimizedDoubleBuffer,true);FlatStyle=FlatStyle.Flat;FlatAppearance.BorderSize=0;Cursor=Cursors.Hand;Font=new Font("Segoe UI",10,FontStyle.Regular);Height=48;TabStop=true;motion.Tick+=(s,e)=>{hover+=(ClientRectangle.Contains(PointToClient(Cursor.Position))?1-hover:-hover)*.25f;if(hover<.01f||hover>.99f)motion.Stop();Invalidate();};}
 protected override void OnMouseEnter(EventArgs e){base.OnMouseEnter(e);motion.Start();}protected override void OnMouseLeave(EventArgs e){base.OnMouseLeave(e);motion.Start();}
 protected override void OnPaint(PaintEventArgs e){var g=e.Graphics;g.SmoothingMode=SmoothingMode.AntiAlias;g.Clear(Parent==null?NativeTheme.Ground:Parent.BackColor);Color bg=Primary?NativeTheme.Violet:Selected?Color.FromArgb(67,52,89):Color.FromArgb(51,42,67);if(hover>.05f)bg=ControlPaint.Light(bg,hover*.1f);if(!Enabled)bg=Color.FromArgb(44,57,76);using(var path=NativeTheme.Round(new RectangleF(0,0,Width-1,Height-1),Navigation?15:14))using(var b=new LinearGradientBrush(new Rectangle(0,0,Math.Max(1,Width),Math.Max(1,Height)),ControlPaint.Light(bg,.13f),bg,75)){g.FillPath(b,path);using(var edge=new Pen(Color.FromArgb(95,228,243,255),1))g.DrawPath(edge,path);}Color fg=!Enabled?NativeTheme.Muted:Primary?Color.FromArgb(30,46,40):Selected?NativeTheme.Violet:NativeTheme.Ink;
  var bounds=new Rectangle(Navigation?48:14,0,Width-(Navigation?58:28),Height);if(Glyph!="")NativeTheme.Icon(g,Glyph,new Rectangle(16,(Height-22)/2,22,22),fg);TextRenderer.DrawText(g,Text,Font,bounds,fg,(Navigation?TextFormatFlags.Left:TextFormatFlags.HorizontalCenter)|TextFormatFlags.VerticalCenter|TextFormatFlags.EndEllipsis|TextFormatFlags.NoPrefix);
  if(Focused&&ShowFocusCues)using(var p=new Pen(NativeTheme.Violet,2)){p.DashStyle=DashStyle.Dot;using(var path=NativeTheme.Round(new RectangleF(3,3,Width-7,Height-7),12))g.DrawPath(p,path);}
 }
 protected override void Dispose(bool disposing){if(disposing)motion.Dispose();base.Dispose(disposing);}
}
class MedalTile:Control {
 public int Hours;public bool Earned;public MedalTile(int h,bool earned){Hours=h;Earned=earned;DoubleBuffered=true;Width=156;Height=190;AccessibleName=h+" hour medal · "+(earned?"earned":"locked");}
 protected override void OnPaint(PaintEventArgs e){var g=e.Graphics;g.SmoothingMode=SmoothingMode.AntiAlias;g.Clear(Color.White);using(var b=new SolidBrush(Color.FromArgb(244,241,250)))using(var path=NativeTheme.Round(new RectangleF(0,0,Width-1,Height-1),20))g.FillPath(b,path);float x=Width/2f,y=72,r=46;using(var b=new SolidBrush(Earned?Color.FromArgb(164,135,218):Color.FromArgb(210,201,228)))g.FillPolygon(b,new[]{new PointF(x-28,y+18),new PointF(x-36,y+67),new PointF(x-9,y+57),new PointF(x+8,y+73),new PointF(x+28,y+18)});using(var b=new LinearGradientBrush(new RectangleF(x-r,y-r,r*2,r*2),Earned?Color.FromArgb(255,240,190):Color.FromArgb(242,236,250),Earned?Color.FromArgb(186,128,43):Color.FromArgb(172,157,198),45))g.FillEllipse(b,x-r,y-r,r*2,r*2);using(var p=new Pen(Color.FromArgb(210,255,255,255),2))g.DrawEllipse(p,x-r+7,y-r+7,r*2-14,r*2-14);using(var f=new Font("Segoe UI",22,FontStyle.Bold))TextRenderer.DrawText(g,Hours.ToString(),f,new Rectangle(0,52,Width,44),Earned?Color.FromArgb(113,71,23):Color.FromArgb(108,91,137),TextFormatFlags.HorizontalCenter);using(var f=new Font("Segoe UI",9))TextRenderer.DrawText(g,"FOCUSED HOURS",f,new Rectangle(0,94,Width,20),NativeTheme.Muted,TextFormatFlags.HorizontalCenter);using(var f=new Font("Segoe UI",10,FontStyle.Bold))TextRenderer.DrawText(g,Earned?"Collected":"Keep growing",f,new Rectangle(0,153,Width,24),NativeTheme.Violet,TextFormatFlags.HorizontalCenter);}
}
}

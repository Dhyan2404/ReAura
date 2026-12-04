using System;
using W=System.Windows;
using C=System.Windows.Controls;
using M=System.Windows.Media;
namespace RegainDhyan {
// Decorative retained drawing, confined to Dhyan's scene. Never captures another window.
// Navigation refracts the scene; tiles soften it behind the content.
sealed class LiquidBorder:C.Border {
 public bool Refract {get;set;}
 public bool FrostTile {get;set;}
 C.ScrollViewer scroll;
 C.StackPanel page;
 M.VisualBrush pageBrush;
 W.Point? pointer;long lastMove;
 readonly M.Brush rim,shine;
 public LiquidBorder(){
  SnapsToDevicePixels=true;
  var edge=new M.LinearGradientBrush{StartPoint=new W.Point(0,0),EndPoint=new W.Point(.8,1)};
  edge.GradientStops.Add(new M.GradientStop(Glass.Color(Glass.Light?"#F2FFFFFF":"#B4FFFFFF"),0));
  edge.GradientStops.Add(new M.GradientStop(Glass.Color("#15FFFFFF"),.38));
  edge.GradientStops.Add(new M.GradientStop(Glass.Color("#0C7195BD"),.7));
  edge.GradientStops.Add(new M.GradientStop(Glass.Color(Glass.Light?"#C0FFFFFF":"#6AA9E7FF"),1));edge.Freeze();rim=edge;
  var spot=new M.RadialGradientBrush(Glass.Color("#09FFFFFF"),Glass.Color("#00FFFFFF"));spot.Freeze();shine=spot;
  MouseMove+=(s,e)=>{if(!Refract||Glass.ReduceTransparency||!W.SystemParameters.ClientAreaAnimation)return;long now=Environment.TickCount64;if(now-lastMove<32)return;lastMove=now;pointer=e.GetPosition(this);InvalidateVisual();};
  MouseLeave+=(s,e)=>{if(!pointer.HasValue)return;pointer=null;InvalidateVisual();};
 }
 // The visual lives in the sibling scroll viewer. Sampling only the page
 // avoids capturing the toolbar itself, popups, the desktop, or other windows.
 public void SampleScrollEdge(C.ScrollViewer source,C.StackPanel content){
  if(Glass.ReduceTransparency||W.SystemParameters.HighContrast)return;
  scroll=source;page=content;
  pageBrush=new M.VisualBrush(content){ViewboxUnits=M.BrushMappingMode.Absolute,Stretch=M.Stretch.Fill,TileMode=M.TileMode.None,AutoLayoutContent=false};
  scroll.ScrollChanged+=(s,e)=>{if(e.VerticalChange!=0||e.ExtentHeightChange!=0)InvalidateVisual();};
 }
 void DrawScrollEdge(M.DrawingContext d,M.Geometry shape,double w,double h){
  if(pageBrush==null||scroll.VerticalOffset<=.5||page.ActualWidth<1)return;
  double band=Math.Min(h,scroll.VerticalOffset);
  pageBrush.Viewbox=new W.Rect(0,scroll.VerticalOffset-band,Math.Min(w,page.ActualWidth),band);
  var strip=new W.Rect(0,h-band,Math.Min(w,page.ActualWidth),band);
  d.PushClip(shape);d.DrawRectangle(pageBrush,null,strip);
  // A shallow magnified edge, drawn with the same live visual brush.
  var rimStrip=new W.Rect(0,Math.Max(h-band,h-7),strip.Width,Math.Min(band,7));
  d.PushClip(new M.RectangleGeometry(rimStrip));d.PushTransform(new M.ScaleTransform(1.045,1.065,w*.5,h));d.DrawRectangle(pageBrush,null,strip);d.Pop();d.Pop();d.Pop();
 }
 protected override void OnRender(M.DrawingContext d){
  double w=ActualWidth,h=ActualHeight;if(w<2||h<2)return;
  if(Glass.ReduceTransparency||W.SystemParameters.HighContrast){base.OnRender(d);return;}
  double radius=Math.Min(CornerRadius.TopLeft,Math.Min(w,h)/2);var rect=new W.Rect(.5,.5,w-1,h-1);var shape=new M.RectangleGeometry(rect,radius,radius);
  if(Refract||(FrostTile&&Glass.Blur>0)){
   var backdrop=FindBackdrop();W.Point origin=new W.Point();bool sample=false;
   try{if(backdrop!=null&&backdrop.IsLoaded){origin=TransformToVisual(backdrop).Transform(new W.Point());sample=true;}}catch(InvalidOperationException){}
   if(sample){
    d.PushClip(shape);DrawScene(d,backdrop,origin,w,h,Refract?1.005:1);
    // Six retained-drawing bevel bands approximate a rounded lens without a GPU loop.
    double bevel=Math.Min(10,radius*.5);M.Geometry outer=shape;
    for(int band=0;Refract&&band<6;band++){double inset=bevel*(band+1)/6;var inside=new M.RectangleGeometry(new W.Rect(inset,inset,Math.Max(0,w-inset*2),Math.Max(0,h-inset*2)),Math.Max(0,radius-inset),Math.Max(0,radius-inset));double depth=1-(band+.5)/6,curve=1-Math.Sqrt(Math.Max(0,1-depth*depth));d.PushClip(new M.CombinedGeometry(M.GeometryCombineMode.Exclude,outer,inside));DrawScene(d,backdrop,origin,w,h,1+curve*.19);d.Pop();outer=inside;}
    d.Pop();
   }
  }
  DrawScrollEdge(d,shape,w,h);
  base.OnRender(d);
  if(Refract||Background!=M.Brushes.Transparent)d.DrawRoundedRectangle(null,new M.Pen(rim,1),rect,radius,radius);
  if(Refract&&pointer.HasValue){d.PushClip(shape);d.DrawEllipse(shine,null,pointer.Value,120,90);d.Pop();}
 }
 GlassBackdrop FindBackdrop(){for(W.DependencyObject node=this;node!=null;node=M.VisualTreeHelper.GetParent(node))if(node is C.Panel panel)foreach(W.UIElement child in panel.Children)if(child is GlassBackdrop backdrop)return backdrop;return null;}
 void DrawScene(M.DrawingContext d,GlassBackdrop scene,W.Point origin,double w,double h,double scale){d.PushTransform(new M.ScaleTransform(scale,scale,w*.5,h*.5));d.PushTransform(new M.TranslateTransform(-origin.X,-origin.Y));GlassBackdrop.Paint(d,scene.ActualWidth,scene.ActualHeight,Glass.Blur);d.Pop();d.Pop();}
}
}

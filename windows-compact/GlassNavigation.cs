using System;
using System.Collections.Generic;
using W=System.Windows;
using C=System.Windows.Controls;
using M=System.Windows.Media;
using A=System.Windows.Media.Animation;
namespace RegainDhyan {
// Persistent WPF controls. A single retained lens moves behind the selected row.
sealed class GlassNavigation:C.Grid {
 internal static readonly string[] Pages={"Today","Planner","Activity","Medals","Devices","Settings"};
 public static int Direction(string from,string to){
  int a=Array.IndexOf(Pages,from),b=Array.IndexOf(Pages,to);return a<0||b<0?0:Math.Sign(b-a);
 }
 readonly C.Border lens;
 readonly M.ScaleTransform stretch=new M.ScaleTransform();
 readonly M.TranslateTransform shift=new M.TranslateTransform();
 readonly Dictionary<string,C.Button> buttons=new Dictionary<string,C.Button>();
 string current="";bool placed;
 public GlassNavigation(Action<string> navigate){
  var shape=new M.TransformGroup();shape.Children.Add(stretch);shape.Children.Add(shift);
  var material=new M.LinearGradientBrush(Glass.Color(Glass.Light?"#EDF8F1":"#3A5B4B"),Glass.Color(Glass.Light?"#D3E9DA":"#284337"),90);
  lens=new LiquidBorder{CornerRadius=new W.CornerRadius(19),Background=Glass.ReduceTransparency||W.SystemParameters.HighContrast?Glass.Selected:material,BorderBrush=Glass.Line,BorderThickness=new W.Thickness(.7),HorizontalAlignment=W.HorizontalAlignment.Left,VerticalAlignment=W.VerticalAlignment.Top,IsHitTestVisible=false,RenderTransform=shape,RenderTransformOrigin=new W.Point(.5,.5)};Children.Add(lens);
  var rows=new C.StackPanel();Children.Add(rows);
  foreach(var page in Pages){
   string target=page;var button=Glass.Button(page,()=>{if(current!=target)navigate(target);});button.HorizontalContentAlignment=W.HorizontalAlignment.Stretch;button.Margin=new W.Thickness(0,0,0,9);button.Background=M.Brushes.Transparent;button.BorderBrush=M.Brushes.Transparent;
   var row=new C.DockPanel{LastChildFill=true};var symbol=new System.Windows.Shapes.Path{Data=M.Geometry.Parse(Path(page)),StrokeThickness=1.7,StrokeStartLineCap=M.PenLineCap.Round,StrokeEndLineCap=M.PenLineCap.Round,StrokeLineJoin=M.PenLineJoin.Round,Width=20,Height=20,Stretch=M.Stretch.Uniform,Margin=new W.Thickness(0,0,12,0),VerticalAlignment=W.VerticalAlignment.Center};symbol.SetBinding(System.Windows.Shapes.Shape.StrokeProperty,new W.Data.Binding("Foreground"){Source=button});C.DockPanel.SetDock(symbol,C.Dock.Left);row.Children.Add(symbol);row.Children.Add(new C.TextBlock{Text=page,VerticalAlignment=W.VerticalAlignment.Center});button.Content=row;buttons.Add(page,button);rows.Children.Add(button);
  }
  Loaded+=(s,e)=>Place(false);SizeChanged+=(s,e)=>Place(false);Unloaded+=(s,e)=>{shift.BeginAnimation(M.TranslateTransform.YProperty,null);placed=false;};
 }
 public void Select(string page){if(current==page)return;current=page;foreach(var pair in buttons){bool active=pair.Key==page;pair.Value.Foreground=active?(W.SystemParameters.HighContrast?W.SystemColors.HighlightTextBrush:Glass.Mint):Glass.Soft;pair.Value.FontWeight=active?W.FontWeights.SemiBold:W.FontWeights.Normal;W.Automation.AutomationProperties.SetHelpText(pair.Value,active?"Current page":"Open "+pair.Key);}Place(true);}
 void Place(bool animate){
  if(!buttons.TryGetValue(current,out var selected)||!selected.IsLoaded||selected.ActualWidth<1)return;
  var target=selected.TransformToAncestor(this).Transform(new W.Point());double from=shift.Y;shift.BeginAnimation(M.TranslateTransform.YProperty,null);shift.Y=target.Y;lens.Width=selected.ActualWidth;lens.Height=selected.ActualHeight;
  stretch.BeginAnimation(M.ScaleTransform.ScaleYProperty,null);
  if(animate&&placed&&Glass.Animations&&W.SystemParameters.ClientAreaAnimation&&!W.SystemParameters.HighContrast){
   var pulse=new A.DoubleAnimationUsingKeyFrames();pulse.KeyFrames.Add(new A.LinearDoubleKeyFrame(1,A.KeyTime.FromTimeSpan(TimeSpan.Zero)));pulse.KeyFrames.Add(new A.LinearDoubleKeyFrame(1.075,A.KeyTime.FromTimeSpan(TimeSpan.FromMilliseconds(90))));pulse.KeyFrames.Add(new A.LinearDoubleKeyFrame(1,A.KeyTime.FromTimeSpan(TimeSpan.FromMilliseconds(240))));
   stretch.BeginAnimation(M.ScaleTransform.ScaleYProperty,pulse);
   shift.BeginAnimation(M.TranslateTransform.YProperty,new A.DoubleAnimation(from,target.Y,TimeSpan.FromMilliseconds(240)){EasingFunction=new A.CubicEase{EasingMode=A.EasingMode.EaseOut}});}
  placed=true;
 }
 static string Path(string page){switch(page){
  case "Today":return "M3,11 L12,3 21,11 M5,10 L5,21 10,21 10,15 14,15 14,21 19,21 19,10";
  case "Planner":return "M5,5 L19,5 Q21,5 21,7 L21,19 Q21,21 19,21 L5,21 Q3,21 3,19 L3,7 Q3,5 5,5 M3,10 L21,10 M8,3 L8,7 M16,3 L16,7 M8,14 L10,14 M14,14 L16,14 M8,18 L10,18";
  case "Activity":return "M5,21 L5,13 M12,21 L12,4 M19,21 L19,9";
  case "Medals":return "M12,3 L15,9 22,10 17,15 18,22 12,18 6,22 7,15 2,10 9,9 Z";
  case "Devices":return "M3,4 L17,4 17,16 3,16 Z M6,20 L14,20 M10,16 L10,20 M19,9 L23,9 23,21 19,21 Z";
  default:return "M3,7 L7,7 M11,7 L21,7 M3,17 L13,17 M17,17 L21,17 M9,5 A2,2 0 1 1 9,9 A2,2 0 1 1 9,5 M15,15 A2,2 0 1 1 15,19 A2,2 0 1 1 15,15";
 }}
}
}

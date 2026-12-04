// Preserve the existing record and backup format when moving from .NET Framework
// to the bundled .NET desktop runtime. Arrays must remain object[], not JsonElement.
using System;
using System.Collections.Generic;
using System.Text.Json;
namespace System.Web.Script.Serialization {
 public sealed class JavaScriptSerializer {
  public int MaxJsonLength { get; set; } = 16000000;
  static readonly JsonSerializerOptions Options=new JsonSerializerOptions { IncludeFields=true,MaxDepth=128 };
  public string Serialize(object value) { var text=JsonSerializer.Serialize(value,Options);if(text.Length>MaxJsonLength)throw new ArgumentException("Record is too large.");return text; }
  public object DeserializeObject(string text) { if(text==null||text.Length>MaxJsonLength)throw new ArgumentException("Invalid record size.");using(var doc=JsonDocument.Parse(text,new JsonDocumentOptions{MaxDepth=128}))return Read(doc.RootElement); }
  static object Read(JsonElement e) { switch(e.ValueKind) {
   case JsonValueKind.Object:var d=new Dictionary<string,object>();foreach(var p in e.EnumerateObject())d[p.Name]=Read(p.Value);return d;
   case JsonValueKind.Array:var a=new List<object>();foreach(var i in e.EnumerateArray())a.Add(Read(i));return a.ToArray();
   case JsonValueKind.String:return e.GetString();
   case JsonValueKind.Number:long n;return e.TryGetInt64(out n)?(object)n:e.GetDouble();
   case JsonValueKind.True:return true;case JsonValueKind.False:return false;default:return null;
  } }
 }
}

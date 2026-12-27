package ir.fourd.app;
import android.app.*; import android.os.*; import android.widget.*; import android.graphics.*;
import android.content.*; import android.provider.MediaStore; import java.io.*; import java.util.*; import java.util.function.*;
public class LessonActivity extends Activity {
  ShapeView v; LinearLayout box; TextView info; SeekBar first; int stage,target;
  static final int[][] SETS={{0},{1,2,3,4},{5,6,8,7},{9},{0,1,2,3,4,5,6,7,8,9}};
  static final String[] TEXT={
   "بُعد یعنی یک جهت مستقل برای اندازه‌گیری. پاره‌خط ایده‌آل فقط طول دارد (محور X). مثال: فاصله دو نقطه روی خط‌کش. سر پاره‌خط را بکشید.",
   "سطح دو بعد دارد: X و Y. طول، اندازه یک خط است (واحد)؛ مساحت، تعداد مربع‌های واحدِ داخل شکل است (واحد مربع). مثال: مستطیل ۴×۳ دوازده مربع دارد.",
   "جسم سه بعد دارد: X ،Y ،Z. اگر مربع را عمود بر سطحش به اندازه ضلعش بکشیم، مکعب می‌سازد. برای چرخش، روی شکل بکشید.",
   "W جهتی مکانی و عمود بر X و Y و Z است که نمی‌توانیم آن را ببینیم. دو مکعب را رأس به رأس وصل کنید تا تسراکت ساخته شود. آنچه می‌بینید فرافکنی (سایه) آن روی صفحه دوبعدی است، نه شکل واقعی‌اش. زمان هم گاهی «بعد چهارم» نامیده می‌شود، اما جهت مکانی نیست. لغزنده «از مکعب به تسراکت» و چرخش‌ها را امتحان کنید.",
   "آزمایشگاه آزاد: شکل، اندازه، رنگ و نمایش را خودتان انتخاب کنید."};
  // پرسش|پاسخ درست|غلط|غلط|توضیح
  static final String[][] QUIZ={
   {"پاره‌خط چند بعد دارد؟|۱|۲|۳|فقط طول دارد.","طول از ۲ تا ۷ روی محور؟|۵|۹|۷|۷−۲=۵","نقطه چند بعد دارد؟|۰|۱|۲|نقطه طول ندارد."},
   {"مساحت مستطیل ۴×۳؟|۱۲|۱۴|۷|۴×۳=۱۲","محیط مربع با ضلع ۵؟|۲۰|۲۵|۱۰|۴×۵=۲۰","واحد مساحت؟|واحد مربع|واحد|واحد مکعب|سطح دوبعدی است."},
   {"حجم مکعب با ضلع ۳؟|۲۷|۹|۵۴|۳×۳×۳=۲۷","مکعب چند یال دارد؟|۱۲|۸|۶|۴ بالا، ۴ پایین، ۴ عمودی.","وجه‌های مکعب چه شکلی‌اند؟|مربع|مثلث|دایره|شش وجه مربعی دارد."},
   {"تسراکت چند رأس دارد؟|۱۶|۸|۳۲|دو مکعب: ۸+۸","چند سلول مکعبی دارد؟|۸|۶|۲۴|مرز آن ۸ مکعب است.","اندازه چهاربعدی با ضلع ۲؟|۱۶|۸|۶۴|۲⁴=۱۶"}};
  @Override protected void onCreate(Bundle s){
    SharedPreferences p=getSharedPreferences("p",0);
    setTheme(p.getBoolean("dark",true)?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
    super.onCreate(s); setContentView(R.layout.activity_lesson);
    stage=getIntent().getIntExtra("stage",0); v=findViewById(R.id.shape); box=findViewById(R.id.box); v.shape=SETS[stage][0];
    if(stage<4)p.edit().putInt("last",stage).apply();
    text(TEXT[stage]).setTextSize(17); info=text("");
    if(SETS[stage].length>1)button("انتخاب شکل",()->{String[] n=new String[SETS[stage].length];for(int i=0;i<n.length;i++)n[i]=Geo.SHAPES[SETS[stage][i]];
      new AlertDialog.Builder(this).setItems(n,(d,i)->{v.shape=SETS[stage][i];v.net=false;refresh();}).show();});
    first=slider("طول a",1,20,(int)v.a,x->v.a=x);
    v.onDrag=()->{first.setProgress((int)v.a-1);refresh();};
    if(stage>0&&stage!=3){slider("عرض / ارتفاع b",1,20,(int)v.b,x->v.b=x);}
    if(stage==2||stage==4)slider("عمق c",1,20,(int)v.c,x->v.c=x);
    if(stage>=3){slider("چرخش XW",0,360,0,x->v.xw=x);slider("چرخش YW",0,360,0,x->v.yw=x);slider("چرخش ZW",0,360,0,x->v.zw=x);
      slider("از مکعب به تسراکت",0,100,100,x->v.morph=x/100f);}
    check("رأس‌ها",x->v.verts=x);check("یال‌ها / ضلع‌ها",x->v.edges=x);check("وجه‌ها / رنگ داخل (خاموش = سیمی)",x->v.faces=x);check("محورها",x->v.axes=x);
    button("تغییر رنگ",()->{int[] cs={0xff4da3ff,0xffb57bff,0xffff7043,0xff26c6a0};int i=0;while(i<3&&cs[i]!=v.color)i++;v.color=cs[(i+1)%4];v.invalidate();});
    if(stage==2||stage==4)button("گسترده مکعب / بازگشت",()->{v.shape=5;v.net=!v.net;refresh();});
    if(stage<4){button("تمرین",this::practice);button("آزمون",()->quiz(0,0));}
    button("ذخیره تصویر",this::save);
    refresh();
  }
  void refresh(){info.setText(Geo.SHAPES[v.shape]+"\n"+Geo.info(v.shape,v.a,v.b,v.c));v.invalidate();}
  TextView text(String s){TextView t=new TextView(this);t.setText(s);t.setPadding(0,8,0,8);box.addView(t);return t;}
  void button(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setOnClickListener(x->r.run());box.addView(b);}
  void check(String s,Consumer<Boolean> f){CheckBox c=new CheckBox(this);c.setText(s);c.setChecked(true);c.setOnCheckedChangeListener((x,on)->{f.accept(on);v.invalidate();});box.addView(c);}
  SeekBar slider(String s,int min,int max,int val,IntConsumer f){
    text(s);SeekBar k=new SeekBar(this);k.setMax(max-min);k.setProgress(val-min);box.addView(k);
    k.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
      public void onProgressChanged(SeekBar x,int i,boolean u){f.accept(i+min);refresh();}
      public void onStartTrackingTouch(SeekBar x){} public void onStopTrackingTouch(SeekBar x){}});
    return k;
  }
  void say(String s){new AlertDialog.Builder(this).setMessage(s).setPositiveButton("باشه",null).show();}
  void practice(){
    if(stage==3){EditText e=new EditText(this);e.setHint("رأس، یال، سلول (با فاصله)");
      new AlertDialog.Builder(this).setTitle("تسراکت را بشمارید").setView(e).setPositiveButton("بررسی",(d,i)->{
        StringBuilder n=new StringBuilder();for(char ch:e.getText().toString().trim().toCharArray())n.append(Character.isDigit(ch)?String.valueOf(Character.digit(ch,10)):" ");
        say(n.toString().trim().replaceAll(" +"," ").equals("16 32 8")?"آفرین!":"پاسخ: ۱۶ رأس، ۳۲ یال، ۸ سلول. هر بعد تازه، رأس‌ها را دو برابر می‌کند.");}).show();return;}
    if(target==0){Random r=new Random();target=stage==0?1+r.nextInt(20):stage==1?(2+r.nextInt(6))*(2+r.nextInt(6)):8*(1+r.nextInt(8));
      v.shape=stage==0?0:stage==1?2:6;v.net=false;refresh();
      say((stage==0?"طول پاره‌خط را ":stage==1?"مستطیلی با مساحت ":"مکعب‌مستطیلی با حجم ")+target+" بسازید و دوباره «تمرین» را بزنید.");}
    else{double m=Geo.measure(v.shape,v.a,v.b,v.c);boolean ok=v.shape==(stage==0?0:stage==1?2:6)&&m==target;
      say(ok?"درست است!":"هدف "+target+" است و مقدار فعلی "+m);if(ok)target=0;}
  }
  void quiz(int i,int score){
    if(i==3){SharedPreferences p=getSharedPreferences("p",0);p.edit().putInt("s"+stage,Math.max(score,p.getInt("s"+stage,0))).apply();say("امتیاز: "+score+" از ۳");return;}
    String[] q=QUIZ[stage][i].split("\\|");List<String> o=new ArrayList<>(Arrays.asList(q[1],q[2],q[3]));Collections.shuffle(o);
    new AlertDialog.Builder(this).setTitle(q[0]).setCancelable(false).setItems(o.toArray(new String[0]),(d,k)->{
      boolean ok=o.get(k).equals(q[1]);
      new AlertDialog.Builder(this).setTitle(ok?"درست":"نادرست").setMessage("پاسخ درست: "+q[1]+"\n"+q[4]).setCancelable(false)
        .setPositiveButton("ادامه",(x,y)->quiz(i+1,score+(ok?1:0))).show();}).show();
  }
  void save(){
    Bitmap m=Bitmap.createBitmap(v.getWidth(),v.getHeight(),Bitmap.Config.ARGB_8888);Canvas g=new Canvas(m);
    g.drawColor(0xff101538);v.draw(g);String name="4thD_"+System.currentTimeMillis()+".png";
    try{OutputStream out;String where="Pictures";
      if(Build.VERSION.SDK_INT>=29){ContentValues c=new ContentValues();c.put(MediaStore.MediaColumns.DISPLAY_NAME,name);c.put(MediaStore.MediaColumns.MIME_TYPE,"image/png");
        out=getContentResolver().openOutputStream(getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,c));}
      else{File f=new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES),name);where=f.getPath();out=new FileOutputStream(f);}
      try(OutputStream o=out){m.compress(Bitmap.CompressFormat.PNG,100,o);} say("ذخیره شد: "+where);
    }catch(Exception e){say("ذخیره نشد: "+e.getMessage());}
  }
}

package ir.fourd.app;
import android.app.*; import android.content.*; import android.os.Bundle; import android.widget.*;
public class MainActivity extends Activity {
  static final String[] NAMES={"دنیای یک‌بعدی","دنیای دوبعدی","دنیای سه‌بعدی","دنیای چهاربعدی"};
  @Override protected void onCreate(Bundle b){
    SharedPreferences p=getSharedPreferences("p",0);
    setTheme(p.getBoolean("dark",true)?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
    super.onCreate(b); setContentView(R.layout.activity_main);
    add("شروع یادگیری",()->new AlertDialog.Builder(this).setItems(NAMES,(d,i)->open(i)).show());
    add("ادامه یادگیری",()->open(p.getInt("last",0)));
    add("آزمایشگاه هندسه",()->open(4));
    add("حالت روشن / تاریک",()->{p.edit().putBoolean("dark",!p.getBoolean("dark",true)).apply();recreate();});
    add("درباره برنامه",()->new AlertDialog.Builder(this).setMessage("آموزش آفلاین ابعاد ۱ تا ۴ برای پایه هشتم.").show());
  }
  @Override protected void onResume(){
    super.onResume(); SharedPreferences p=getSharedPreferences("p",0); int s=0;
    for(int i=0;i<4;i++) s+=p.getInt("s"+i,0);
    ((TextView)findViewById(R.id.progress)).setText("امتیاز: "+s+" از ۱۲ — پیشرفت: "+s*100/12+"٪");
  }
  void open(int i){startActivity(new Intent(this,LessonActivity.class).putExtra("stage",i));}
  void add(String t,Runnable r){Button v=new Button(this);v.setText(t);v.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff4b3fa8));v.setTextColor(-1);v.setOnClickListener(x->r.run());((LinearLayout)findViewById(R.id.box)).addView(v,-1,-2);}
}

package ir.fourd.app;
public final class Geo {
  public static final String[] SHAPES={"پاره‌خط","مربع","مستطیل","مثلث","دایره","مکعب","مکعب‌مستطیل","هرم","کره","تسراکت"};
  /** a = x, b = y (ارتفاع), c = z */
  public static double measure(int s,double a,double b,double c){
    switch(s){case 0:return a;case 1:return a*a;case 2:return a*b;case 3:return a*b/2;case 4:return Math.PI*a*a/4;
    case 5:return a*a*a;case 6:return a*b*c;case 7:return a*c*b/3;case 8:return Math.PI*a*a*a/6;default:return a*a*a*a;}
  }
  public static String info(int s,double a,double b,double c){
    String m=String.format("%.2f",measure(s,a,b,c));
    switch(s){
      case 0:return "طول = "+m+" واحد";
      case 1:return "مساحت = a² = "+m+"\nمحیط = 4a = "+4*a;
      case 2:return "مساحت = a×b = "+m+"\nمحیط = 2(a+b) = "+2*(a+b);
      case 3:return "مساحت = a×b÷2 = "+m+"\nمحیط = "+String.format("%.2f",a+2*Math.hypot(a/2,b));
      case 4:return "a قطر است؛ مساحت = πr² = "+m+"\nمحیط = πa = "+String.format("%.2f",Math.PI*a);
      case 5:return "حجم = a³ = "+m+"\nمساحت سطح = 6a² = "+6*a*a+"\n۸ رأس، ۱۲ یال، ۶ وجه";
      case 6:return "حجم = a×b×c = "+m+"\nمساحت سطح = "+2*(a*b+b*c+a*c)+"\n۸ رأس، ۱۲ یال، ۶ وجه";
      case 7:return "حجم = a×c×b÷3 = "+m+"\nمساحت سطح = "+String.format("%.2f",a*c+a*Math.hypot(c/2,b)+c*Math.hypot(a/2,b))+"\n۵ رأس، ۸ یال، ۵ وجه";
      case 8:return "a قطر است؛ حجم = 4πr³÷3 = "+m+"\nمساحت سطح = πa² = "+String.format("%.2f",Math.PI*a*a)+"\nکره رأس و یال ندارد.";
      default:return "اندازه چهاربعدی = a⁴ = "+m+"\n۱۶ رأس، ۳۲ یال، ۲۴ وجه مربعی، ۸ سلول مکعبی";
    }
  }
  public static void rotate(double[] v,int i,int j,double t){
    double x=v[i],y=v[j];v[i]=x*Math.cos(t)-y*Math.sin(t);v[j]=x*Math.sin(t)+y*Math.cos(t);
  }
}

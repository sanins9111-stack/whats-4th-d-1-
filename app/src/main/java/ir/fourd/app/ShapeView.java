package ir.fourd.app;
import android.content.Context; import android.graphics.*; import android.util.AttributeSet; import android.view.*;
public class ShapeView extends View {
  int shape,color=0xff4da3ff; float a=8,b=5,c=6,xw,yw,zw,morph=1;
  boolean verts=true,edges=true,faces=true,axes=true,net;
  double rx=.4,ry=.6; float lx,ly,u; Runnable onDrag;
  final Paint p=new Paint(1);
  public ShapeView(Context x,AttributeSet s){super(x,s);}
  boolean solid(){return shape>=5;}
  float[] project(double x,double y,double z,double w){
    double[] v={x,y,z,w};
    if(shape==9){Geo.rotate(v,0,3,Math.toRadians(xw));Geo.rotate(v,1,3,Math.toRadians(yw));Geo.rotate(v,2,3,Math.toRadians(zw));
      double k=3*a/2/(3*a/2-v[3]*.6); for(int i=0;i<3;i++)v[i]*=k;}
    if(solid()){Geo.rotate(v,0,2,ry);Geo.rotate(v,1,2,rx);}
    return new float[]{getWidth()/2f+(float)v[0]*u,getHeight()/2f-(float)v[1]*u};
  }
  void line(Canvas g,float[] s,float[] t,int col,float w){p.setStyle(Paint.Style.STROKE);p.setColor(col);p.setStrokeWidth(w);g.drawLine(s[0],s[1],t[0],t[1],p);}
  void poly(Canvas g,float[][] q){
    Path h=new Path();h.moveTo(q[0][0],q[0][1]);for(float[] v:q)h.lineTo(v[0],v[1]);h.close();
    if(faces){p.setStyle(Paint.Style.FILL);p.setColor(color);p.setAlpha(45);g.drawPath(h,p);}
    if(edges){p.setStyle(Paint.Style.STROKE);p.setColor(color);p.setStrokeWidth(4);g.drawPath(h,p);}
  }
  void dot(Canvas g,float[] v){if(!verts)return;p.setStyle(Paint.Style.FILL);p.setColor(0xffffb020);g.drawCircle(v[0],v[1],9,p);}
  @Override protected void onDraw(Canvas g){
    u=Math.min(getWidth(),getHeight())/(shape==0?24f:28f);
    double L=12;int[] col={0xffe53935,0xff43a047,0xff1e88e5,0xff8e24aa};String[] nm={"X","Y","Z","W"};
    int n=shape==0?1:shape<5?2:shape<9?3:4;
    if(axes)for(int i=0;i<n;i++){double[] v=new double[4];v[i]=i==3?a:L;float[] e=project(v[0],v[1],v[2],v[3]);
      if(i==3&&xw==0&&yw==0&&zw==0){e=new float[]{getWidth()/2f+8*u,getHeight()/2f+8*u};}
      line(g,project(0,0,0,0),e,col[i],3);p.setStyle(Paint.Style.FILL);p.setTextSize(36);g.drawText(nm[i],e[0],e[1],p);}
    double x=a/2,y=(shape==1||shape==5?a:b)/2,z=(shape==5?a:c)/2;
    if(net&&shape==5){float s=Math.min(a*u,getWidth()/4.5f),ox=getWidth()/2f-2*s,oy=getHeight()/2f-1.5f*s;
      int[][] cells={{0,1},{1,1},{2,1},{3,1},{1,0},{1,2}};
      for(int[] q:cells){float l=ox+q[0]*s,t=oy+q[1]*s;poly(g,new float[][]{{l,t},{l+s,t},{l+s,t+s},{l,t+s}});}return;}
    if(shape==0){float[] s=project(-x,0,0,0),t=project(x,0,0,0);line(g,s,t,color,8);dot(g,s);dot(g,t);}
    else if(shape==3){float[][] q={project(-x,-y,0,0),project(x,-y,0,0),project(0,y,0,0)};poly(g,q);for(float[] v:q)dot(g,v);}
    else if(shape==4){p.setColor(color);if(faces){p.setStyle(Paint.Style.FILL);p.setAlpha(45);g.drawCircle(getWidth()/2f,getHeight()/2f,(float)x*u,p);}
      if(edges){p.setStyle(Paint.Style.STROKE);p.setAlpha(255);p.setStrokeWidth(4);g.drawCircle(getWidth()/2f,getHeight()/2f,(float)x*u,p);}}
    else if(shape==7){float[][] q={project(-x,-y,-z,0),project(x,-y,-z,0),project(x,-y,z,0),project(-x,-y,z,0),project(0,y,0,0)};
      poly(g,new float[][]{q[0],q[1],q[2],q[3]});for(int i=0;i<4;i++)poly(g,new float[][]{q[i],q[(i+1)%4],q[4]});for(float[] v:q)dot(g,v);}
    else if(shape==8){for(int k=0;k<12;k++){float[] o=null,m=null;for(int i=0;i<=36;i++){double t=i*Math.PI/18,f=k*Math.PI/6;
        float[] s=project(x*Math.cos(t)*Math.cos(f),x*Math.sin(t),x*Math.cos(t)*Math.sin(f),0);if(o!=null&&edges)line(g,o,s,color,2);o=s;
        if(k<5){double h=(k-2)*Math.PI/6;float[] r=project(x*Math.cos(h)*Math.cos(t),x*Math.sin(h),x*Math.cos(h)*Math.sin(t),0);if(m!=null&&edges)line(g,m,r,color,2);m=r;}}}
      if(faces){p.setStyle(Paint.Style.FILL);p.setColor(color);p.setAlpha(45);g.drawCircle(getWidth()/2f,getHeight()/2f,(float)x*u,p);}}
    else{ // مربع، مستطیل، مکعب، مکعب‌مستطیل، تسراکت
      if(shape==9){y=x;z=x;}
      float[][] q=new float[1<<n][];
      for(int i=0;i<q.length;i++)q[i]=project((i&1)>0?x:-x,(i&2)>0?y:-y,n>2?((i&4)>0?z:-z):0,n>3?((i&8)>0?x:-x)*morph:0);
      for(int s=0;s<n;s++)for(int t=s+1;t<n;t++)for(int i=0;i<q.length;i++){int m=1<<s,k=1<<t;
        if((i&(m|k))==0)poly(g,new float[][]{q[i],q[i|m],q[i|m|k],q[i|k]});}
      if(n==2&&edges){for(double i=-x+1;i<x;i++)line(g,project(i,-y,0,0),project(i,y,0,0),0x88888888,1);
        for(double i=-y+1;i<y;i++)line(g,project(-x,i,0,0),project(x,i,0,0),0x88888888,1);}
      for(float[] v:q)dot(g,v);
    }
  }
  @Override public boolean onTouchEvent(MotionEvent e){
    if(e.getAction()==MotionEvent.ACTION_MOVE){
      if(solid()){ry+=(e.getX()-lx)*.01;rx+=(e.getY()-ly)*.01;}
      else if(shape==0){a=Math.max(1,Math.min(20,Math.round(Math.abs(e.getX()-getWidth()/2f)*2/u)));if(onDrag!=null)onDrag.run();}
      invalidate();}
    lx=e.getX();ly=e.getY();return true;
  }
}

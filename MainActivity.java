package com.example.locationsimulation;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.content.Context;
import java.util.Locale;

public class MainActivity extends Activity {
    private SimulationView simulation;
    private TextView status;
    private int speed = 100;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(18, 12, 18, 12); root.setBackgroundColor(Color.rgb(16,21,29));
        TextView title = label("Location Simulation Lab", 22, Color.WHITE); root.addView(title);
        TextView note = label("Simulator intern pentru testarea propriei aplicații — nu modifică locația sistemului.", 13, Color.rgb(170,185,196)); root.addView(note);
        simulation = new SimulationView(this); root.addView(simulation, new LinearLayout.LayoutParams(-1, 0, 1));
        status = label("Atinge harta pentru Start, apoi Finish.", 14, Color.WHITE); root.addView(status);
        LinearLayout controls = new LinearLayout(this); controls.setOrientation(LinearLayout.VERTICAL);
        TextView speedLabel = label("Viteză simulare: 100%", 13, Color.WHITE); controls.addView(speedLabel);
        SeekBar seek = new SeekBar(this); seek.setMax(400); seek.setProgress(0); controls.addView(seek);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { public void onProgressChanged(SeekBar b,int p,boolean u){ speed=100+p; speedLabel.setText("Viteză simulare: "+speed+"%"); } public void onStartTrackingTouch(SeekBar b){} public void onStopTrackingTouch(SeekBar b){} });
        LinearLayout buttons = new LinearLayout(this); buttons.setGravity(Gravity.CENTER); buttons.setPadding(0, 4, 0, 0);
        Button travel = button("Start Travel"), cycle = button("Orbită 20 m"), stop = button("Stop"), reset = button("Reset");
        buttons.addView(travel); buttons.addView(cycle); buttons.addView(stop); buttons.addView(reset); controls.addView(buttons); root.addView(controls);
        travel.setOnClickListener(v -> { simulation.startTravel(speed); status.setText("Travel intern în desfășurare • ETA: "+simulation.eta(speed)); });
        cycle.setOnClickListener(v -> { simulation.startOrbit(speed); status.setText("Orbită locală de 20 m în simulare • fără injecție GPS"); });
        stop.setOnClickListener(v -> { simulation.stop(); status.setText("Simulare oprită."); });
        reset.setOnClickListener(v -> { simulation.reset(); status.setText("Atinge harta pentru Start, apoi Finish."); });
        setContentView(root);
    }
    private TextView label(String s,int size,int color){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); t.setPadding(0,5,0,5); return t; }
    private Button button(String s){ Button b=new Button(this); b.setText(s); b.setTextSize(11); return b; }

    static class SimulationView extends View {
        Paint p=new Paint(1); PointF start, finish, current; boolean running=false, orbit=false; float phase=0; long last;
        Handler handler=new Handler();
        Runnable tick=new Runnable(){ public void run(){ if(!running)return; long now=System.currentTimeMillis(); float dt=Math.min(80, now-last)/1000f; last=now; phase += dt*(orbit?1.5f:0.22f); if(orbit){ if(current==null) current=finish!=null?new PointF(finish.x,finish.y):new PointF(getWidth()/2f,getHeight()/2f); current.x=(finish!=null?finish.x:getWidth()/2f)+(float)Math.cos(phase)*22; current.y=(finish!=null?finish.y:getHeight()/2f)+(float)Math.sin(phase)*22; } else if(start!=null&&finish!=null){ float t=Math.min(1,phase); current=new PointF(start.x+(finish.x-start.x)*t,start.y+(finish.y-start.y)*t); if(t>=1){running=false;} } invalidate(); if(running)handler.postDelayed(this,40); }};
        SimulationView(Context c){super(c); p.setStrokeWidth(3); setBackgroundColor(Color.rgb(24,32,42));}
        @Override protected void onDraw(Canvas c){ super.onDraw(c); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1); p.setColor(Color.rgb(51,72,86)); for(int x=0;x<getWidth();x+=48)c.drawLine(x,0,x,getHeight(),p); for(int y=0;y<getHeight();y+=48)c.drawLine(0,y,getWidth(),y,p); if(start!=null&&finish!=null){p.setColor(Color.rgb(98,215,198));p.setStrokeWidth(5);c.drawLine(start.x,start.y,finish.x,finish.y,p);} if(orbit&&finish!=null){p.setColor(Color.rgb(239,180,76));p.setStyle(Paint.Style.STROKE);c.drawCircle(finish.x,finish.y,22,p);} marker(c,start,Color.rgb(82,160,255),"S"); marker(c,finish,Color.rgb(238,100,111),"F"); marker(c,current,Color.rgb(255,215,90),"●"); p.setStyle(Paint.Style.FILL); p.setTextSize(12);p.setColor(Color.rgb(170,185,196));c.drawText("suprafață abstractă de test",14,22,p); }
        void marker(Canvas c,PointF q,int color,String text){if(q==null)return;p.setStyle(Paint.Style.FILL);p.setColor(color);c.drawCircle(q.x,q.y,10,p);p.setColor(Color.BLACK);p.setTextSize(11);p.setTextAlign(Paint.Align.CENTER);c.drawText(text,q.x,q.y+4,p);p.setTextAlign(Paint.Align.LEFT);}
        @Override public boolean onTouchEvent(android.view.MotionEvent e){if(e.getAction()!=MotionEvent.ACTION_UP)return true; PointF q=new PointF(e.getX(),e.getY()); if(start==null){start=q;}else if(finish==null){finish=q;}else{finish=q;} current=null; invalidate(); return true;}
        void startTravel(int speed){if(start==null||finish==null)return; stop(); orbit=false; phase=0; current=new PointF(start.x,start.y); running=true;last=System.currentTimeMillis();handler.post(tick);}
        void startOrbit(int speed){if(finish==null&&start!=null)finish=new PointF(start.x,start.y); if(finish==null)return; stop();orbit=true;phase=0;running=true;last=System.currentTimeMillis();handler.post(tick);}
        void stop(){running=false;handler.removeCallbacks(tick);}
        void reset(){stop();start=finish=current=null;orbit=false;invalidate();}
        String eta(int speed){if(start==null||finish==null)return "n/a";return String.format(Locale.US,"%.1fs",Math.max(1,20/speed*100.0));}
    }
}

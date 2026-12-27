package ir.fourd.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class ShapeView extends View {
    int shape;
    int color = 0xff5d9cff;
    float a = 8, b = 5, c = 6, xw, yw, zw, morph = 1f;
    boolean verts = true, edges = true, faces = true, axes = true, net;
    double rx = .4, ry = .6;
    float lx, ly, unit;
    Runnable onDrag;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public ShapeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setFocusable(true);
        setClickable(true);
    }

    private boolean solid() {
        return shape >= 5;
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private float[] project(double x, double y, double z, double w) {
        double[] point = {x, y, z, w};
        if (shape == 9) {
            Geo.rotate(point, 0, 3, Math.toRadians(xw));
            Geo.rotate(point, 1, 3, Math.toRadians(yw));
            Geo.rotate(point, 2, 3, Math.toRadians(zw));
            double denominator = Math.max(2.0, 3 * a / 2 - point[3] * .6);
            double perspective = 3 * a / 2 / denominator;
            for (int i = 0; i < 3; i++) point[i] *= perspective;
        }
        if (solid()) {
            Geo.rotate(point, 0, 2, ry);
            Geo.rotate(point, 1, 2, rx);
        }
        return new float[]{
                getWidth() / 2f + (float) point[0] * unit,
                getHeight() / 2f - (float) point[1] * unit
        };
    }

    private int alphaColor(int source, int alpha) {
        return Color.argb(alpha, Color.red(source), Color.green(source), Color.blue(source));
    }

    private void line(Canvas canvas, float[] start, float[] end, int tint, float width) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(alphaColor(tint, 48));
        paint.setStrokeWidth(width + dp(5));
        canvas.drawLine(start[0], start[1], end[0], end[1], paint);
        paint.setColor(tint);
        paint.setStrokeWidth(width);
        canvas.drawLine(start[0], start[1], end[0], end[1], paint);
    }

    private void polygon(Canvas canvas, float[][] points) {
        if (points.length < 3) return;
        Path path = new Path();
        path.moveTo(points[0][0], points[0][1]);
        for (int i = 1; i < points.length; i++) {
            path.lineTo(points[i][0], points[i][1]);
        }
        path.close();

        if (faces) {
            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(alphaColor(color, 32));
            canvas.drawPath(path, paint);
        }
        if (edges) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(alphaColor(color, 54));
            paint.setStrokeWidth(dp(7));
            canvas.drawPath(path, paint);
            paint.setColor(color);
            paint.setStrokeWidth(dp(1.8f));
            canvas.drawPath(path, paint);
        }
    }

    private void vertex(Canvas canvas, float[] point) {
        if (!verts) return;
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(alphaColor(color, 72));
        canvas.drawCircle(point[0], point[1], dp(8), paint);
        paint.setColor(0xfff3f5ff);
        canvas.drawCircle(point[0], point[1], dp(3.2f), paint);
    }

    private void drawGrid(Canvas canvas) {
        float step = dp(34);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(0.65f));
        paint.setColor(0x182b83bb);
        for (float x = getWidth() / 2f % step; x < getWidth(); x += step) {
            canvas.drawLine(x, 0, x, getHeight(), paint);
        }
        for (float y = getHeight() / 2f % step; y < getHeight(); y += step) {
            canvas.drawLine(0, y, getWidth(), y, paint);
        }

        float radius = Math.max(getWidth(), getHeight()) * .62f;
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new RadialGradient(getWidth() / 2f, getHeight() / 2f,
                radius, new int[]{0x302a58a2, 0x0010182f},
                null, Shader.TileMode.CLAMP));
        canvas.drawCircle(getWidth() / 2f, getHeight() / 2f, radius, paint);
        paint.setShader(null);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(0xff0b1227);
        drawGrid(canvas);
        unit = Math.min(getWidth(), getHeight()) / (shape == 0 ? 24f : 28f);

        int[] axisColors = {0xffe66e83, 0xff4cd2b8, 0xff5d9cff, 0xffb77cff};
        String[] axisNames = {"X", "Y", "Z", "W"};
        int dimensions = shape == 0 ? 1 : shape < 5 ? 2 : shape < 9 ? 3 : 4;
        float[] origin = project(0, 0, 0, 0);

        if (axes) {
            for (int i = 0; i < dimensions; i++) {
                double[] endpoint = new double[4];
                endpoint[i] = i == 3 ? a : 12;
                float[] end = project(endpoint[0], endpoint[1], endpoint[2], endpoint[3]);
                if (i == 3 && xw == 0 && yw == 0 && zw == 0) {
                    end = new float[]{getWidth() / 2f + 8 * unit,
                            getHeight() / 2f + 8 * unit};
                }
                line(canvas, origin, end, axisColors[i], dp(1.1f));
                paint.setShader(null);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(axisColors[i]);
                paint.setTextSize(dp(12));
                paint.setTypeface(android.graphics.Typeface.create(
                        "sans-serif-medium", android.graphics.Typeface.BOLD));
                canvas.drawText(axisNames[i], end[0] + dp(5), end[1] - dp(5), paint);
            }
        }

        double x = a / 2.0;
        double y = (shape == 1 || shape == 5 ? a : b) / 2.0;
        double z = (shape == 5 ? a : c) / 2.0;

        if (net && shape == 5) {
            float side = Math.min(a * unit, getWidth() / 4.5f);
            float left = getWidth() / 2f - 2 * side;
            float top = getHeight() / 2f - 1.5f * side;
            int[][] cells = {{0, 1}, {1, 1}, {2, 1}, {3, 1}, {1, 0}, {1, 2}};
            for (int[] cell : cells) {
                float l = left + cell[0] * side;
                float t = top + cell[1] * side;
                polygon(canvas, new float[][]{
                        {l, t}, {l + side, t}, {l + side, t + side}, {l, t + side}
                });
            }
            return;
        }

        if (shape == 0) {
            float[] start = project(-x, 0, 0, 0);
            float[] end = project(x, 0, 0, 0);
            line(canvas, start, end, color, dp(3));
            vertex(canvas, start);
            vertex(canvas, end);
        } else if (shape == 3) {
            float[][] triangle = {
                    project(-x, -y, 0, 0),
                    project(x, -y, 0, 0),
                    project(0, y, 0, 0)
            };
            polygon(canvas, triangle);
            for (float[] point : triangle) vertex(canvas, point);
        } else if (shape == 4) {
            paint.setShader(null);
            if (faces) {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(alphaColor(color, 38));
                canvas.drawCircle(getWidth() / 2f, getHeight() / 2f,
                        (float) x * unit, paint);
            }
            if (edges) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dp(1.8f));
                paint.setColor(color);
                canvas.drawCircle(getWidth() / 2f, getHeight() / 2f,
                        (float) x * unit, paint);
            }
        } else if (shape == 7) {
            float[][] points = {
                    project(-x, -y, -z, 0), project(x, -y, -z, 0),
                    project(x, -y, z, 0), project(-x, -y, z, 0),
                    project(0, y, 0, 0)
            };
            polygon(canvas, new float[][]{points[0], points[1], points[2], points[3]});
            for (int i = 0; i < 4; i++) {
                polygon(canvas, new float[][]{points[i], points[(i + 1) % 4], points[4]});
            }
            for (float[] point : points) vertex(canvas, point);
        } else if (shape == 8) {
            if (edges) {
                for (int latitude = 0; latitude < 12; latitude++) {
                    float[] previous = null;
                    for (int step = 0; step <= 36; step++) {
                        double angle = step * Math.PI / 18;
                        double longitude = latitude * Math.PI / 6;
                        float[] point = project(
                                x * Math.cos(angle) * Math.cos(longitude),
                                x * Math.sin(angle),
                                x * Math.cos(angle) * Math.sin(longitude), 0);
                        if (previous != null) {
                            line(canvas, previous, point, color, dp(0.9f));
                        }
                        previous = point;
                    }
                }
                for (int latitude = 1; latitude < 6; latitude++) {
                    double phi = (latitude - 3) * Math.PI / 7;
                    float[] previous = null;
                    for (int step = 0; step <= 36; step++) {
                        double angle = step * Math.PI / 18;
                        float[] point = project(x * Math.cos(phi) * Math.cos(angle),
                                x * Math.sin(phi), x * Math.cos(phi) * Math.sin(angle), 0);
                        if (previous != null) {
                            line(canvas, previous, point, color, dp(0.8f));
                        }
                        previous = point;
                    }
                }
            }
            if (faces) {
                paint.setShader(null);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(alphaColor(color, 18));
                canvas.drawCircle(getWidth() / 2f, getHeight() / 2f,
                        (float) x * unit, paint);
            }
        } else {
            if (shape == 9) {
                y = x;
                z = x;
            }
            int dimensionsCount = shape == 9 ? 4 : 3;
            float[][] points = new float[1 << dimensionsCount][];
            for (int i = 0; i < points.length; i++) {
                points[i] = project(
                        (i & 1) != 0 ? x : -x,
                        (i & 2) != 0 ? y : -y,
                        dimensionsCount > 2 ? ((i & 4) != 0 ? z : -z) : 0,
                        dimensionsCount > 3 ? ((i & 8) != 0 ? x : -x) * morph : 0);
            }
            for (int first = 0; first < dimensionsCount; first++) {
                for (int second = first + 1; second < dimensionsCount; second++) {
                    int firstBit = 1 << first;
                    int secondBit = 1 << second;
                    for (int i = 0; i < points.length; i++) {
                        if ((i & (firstBit | secondBit)) == 0) {
                            polygon(canvas, new float[][]{
                                    points[i], points[i | firstBit],
                                    points[i | firstBit | secondBit], points[i | secondBit]
                            });
                        }
                    }
                }
            }
            if (dimensionsCount == 2 && edges) {
                for (double i = -x + 1; i < x; i++) {
                    line(canvas, project(i, -y, 0, 0), project(i, y, 0, 0),
                            0x668ca9d8, dp(.65f));
                }
                for (double i = -y + 1; i < y; i++) {
                    line(canvas, project(-x, i, 0, 0), project(x, i, 0, 0),
                            0x668ca9d8, dp(.65f));
                }
            }
            for (float[] point : points) vertex(canvas, point);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                lx = event.getX();
                ly = event.getY();
                return true;
            case MotionEvent.ACTION_MOVE:
                if (solid()) {
                    ry += (event.getX() - lx) * .01;
                    rx += (event.getY() - ly) * .01;
                } else if (shape == 0) {
                    a = Math.max(1, Math.min(20,
                            Math.round(Math.abs(event.getX() - getWidth() / 2f) * 2 / unit)));
                    if (onDrag != null) onDrag.run();
                }
                lx = event.getX();
                ly = event.getY();
                invalidate();
                return true;
            case MotionEvent.ACTION_UP:
                performClick();
                return true;
            case MotionEvent.ACTION_CANCEL:
                return true;
            default:
                return true;
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }
}

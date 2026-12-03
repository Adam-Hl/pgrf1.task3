package controller;

import raster.Raster;
import scene.Scene;
import solid.Solid;
import transforms.Camera;
import transforms.Mat4;
import transforms.Point2D;
import transforms.Point3D;
import utils.PointUtil;

import java.nio.channels.Pipe;

public class FindClosest {
    private Scene scene;
    private double maxDistance;

    public FindClosest(Scene scene, double maxDistance) {
        this.scene = scene;
        this.maxDistance = maxDistance;
    }

    public Point3D findClosestPoint(int mouseX, int mouseY) {
        double closestDistance = maxDistance;
        Point3D closestPoint = null;
        Record output;
        // hledání nejbližšího bodu tvaru k aktuální pozici myši pomocí Pythagorovy věty
        for (Solid solid : scene.getSolids()) {
            for (Point3D point : solid.getVb()) {
                    double distance = Math.sqrt(Math.pow(point.getX() - mouseX, 2) + Math.pow(point.getY() - mouseY, 2));
                    if (distance < closestDistance) {
                        closestDistance = distance;
                        closestPoint = point;
                }
            }
        }
        return closestPoint;
    }

    public Solid findClosestSolid(int mouseX, int mouseY, Raster raster, Mat4 projectionMatrix, Camera camera) {
        double closestDistance = maxDistance;
        Solid closestSolid = null;
        PointUtil pointUtil = new PointUtil(raster);
        // hledání nejbližšího tvaru k aktuální pozici myši v 3D prostoru
        System.out.println("----");
        for (Solid solid : scene.getSolids()) {
            Point3D center = solid.getCenter();
            Point2D center2D = pointUtil.get2DCoordinates(center, projectionMatrix, camera);
            double distance = Math.sqrt(Math.pow(center2D.getX() - mouseX, 2) + Math.pow(center2D.getY() - mouseY, 2));
            System.out.println("Distance: " + distance);
            if (distance < closestDistance) {
                System.out.println("Closest solid: " + solid + " distance: " + distance);
                closestDistance = distance;
                closestSolid = solid;
            }
        }
        return closestSolid;
    }
}

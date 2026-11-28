
package firstRobot;

import java.awt.Color;
import robocode.*;
import robocode.util.Utils;

public class Robot extends TeamRobot
{
    // KNOWLEDGE BASE
    double lastEnemyx;
    double lastEnemyY;
    String lastEnemyName;
    long lastScanTime;
    boolean enemySeen = false;

    // movement variables
    int corner = 0;
    double targetX;
    double targetY;

    // MAIN METHOD
    public void run()
    {
        // set the colors
        setBodyColor(Color.pink);
        setGunColor(Color.blue);
        setRadarColor(Color.green);
        setScanColor(Color.blue);
        setBulletColor(Color.black);

        setAdjustRadarForRobotTurn(true);
        setAdjustRadarForGunTurn(true);
        setAdjustGunForRobotTurn(true);

        // set the first target: top-right corner
        targetX = getBattleFieldWidth() - 60;
        targetY = getBattleFieldHeight() - 60;

        setTurnRadarLeft(Double.POSITIVE_INFINITY);

        while (true)
        {
            int state = 0;

            switch (state)
            {
                case 0:
                    moveSoldier();
                    break;

                case 1:
                    break;

                case 2:
                    break;

                default:
                    patrol();
                    break;
            }

            execute();
        }
    }

    // soldier movement
    public void moveSoldier()
    {
        // if we recently saw an enemy
        if (enemySeen && getTime() - lastScanTime < 20)
        {
            // check if enemy is close on both axes
            double dx = lastEnemyx - getX();
            double dy = lastEnemyY - getY();

            if (dx < 0) dx = -dx;
            if (dy < 0) dy = -dy;

            if (dx < 150 && dy < 150)
            {
                // escape
                setTurnRight(90);
                setBack(100);
            }
            else
            {
                patrol();
            }
        }
        else
        {
            // No recent enemy: patrol
            patrol();
        }
    }

    // PATROL BETWEEN FOUR CORNERS
    public void patrol()
    {
        // if we are close enough to the target
        if (getX() > targetX - 25 && getX() < targetX + 25
            && getY() > targetY - 25 && getY() < targetY + 25)
        {
            // choose the next corner
            corner = corner + 1;

            if (corner > 3)
            {
                corner = 0;
            }

            if (corner == 0)
            {
                targetX = getBattleFieldWidth() - 60;
                targetY = getBattleFieldHeight() - 60;
            }
            else if (corner == 1)
            {
                targetX = getBattleFieldWidth() - 60;
                targetY = 60;
            }
            else if (corner == 2)
            {
                targetX = 60;
                targetY = 60;
            }
            else
            {
                targetX = 60;
                targetY = getBattleFieldHeight() - 60;
            }
        }

        // movement toward the target
        if (getX() < targetX)
        {
            setTurnRight(45);
            setAhead(100);
        }
        else if (getX() > targetX)
        {
            setTurnLeft(45);
            setAhead(100);
        }
        else if (getY() < targetY)
        {
            setAhead(100);
        }
        else if (getY() > targetY)
        {
            setBack(100);
        }
    }

    // DETECTION, AIMING, AND FIRING
    public void onScannedRobot(ScannedRobotEvent e)
    {
        if (isTeammate(e.getName())) {
            return;
        }
        // calculate enemy direction
        double enemyBearing =
            getHeading() + e.getBearing();

        // convert direction to radians
        double bearingRadians =
            Math.toRadians(enemyBearing);

        // calculate enemy position
        lastEnemyx = getX()
            + Math.sin(bearingRadians) * e.getDistance();

        lastEnemyY = getY()
            + Math.cos(bearingRadians) * e.getDistance();

        // save enemy information
        lastEnemyName = e.getName();
        lastScanTime = e.getTime();
        enemySeen = true;

        // calculate how far the gun must turn
        double gunTurn = Utils.normalRelativeAngleDegrees(
            enemyBearing - getGunHeading()
        );

        // aim the gun at the enemy
        setTurnGunRight(gunTurn);

        // fire when the gun is almost lined up and ready
        if (Math.abs(gunTurn) < 5 && getGunHeat() == 0)
        {
            setFire(2);
        }

        out.println("Robot: " + lastEnemyName
            + " | X: " + (int) lastEnemyx
            + " | Y: " + (int) lastEnemyY);
    }

    // if bot hits the wall
    public void onHitWall(HitWallEvent e)
    {
        setBack(100);
        setTurnRight(90);
    }

    // if bot hits the other robot
    public void onHitRobot(HitRobotEvent e)
    {
        setBack(100);
        setTurnRight(90);
    }
}


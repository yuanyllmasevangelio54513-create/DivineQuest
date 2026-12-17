import java.awt.Rectangle;

public class CollisionManager {

    // true if the box cannot be there
    public boolean isBlocked(GameArea area, Rectangle box) {
        if (box.x < 0 || box.y < 0 || box.x + box.width > area.getWidthPx() || box.y + box.height > area.getHeightPx()) {
            return true;
        }
        if (area.isSolid(box)) {
            return true;
        }
        for (int i = 0; i < area.getObstacles().size(); i++) {
            if (area.getObstacles().get(i).getHitBox().intersects(box)) {
                return true;
            }
        }
        for (int i = 0; i < area.getNpcs().size(); i++) {
            if (area.getNpcs().get(i).getHitbox().intersects(box)) {
                return true;
            }
        }
        return false;
    }
}

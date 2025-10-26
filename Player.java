import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class Player {
    private int position = 1;
    private Circle token;
    
    public Player(Color color, int tileSize) {
      
    }
    
    public Circle getToken() {
        return token;
    }
    
    public void setToken(Circle token) {
        this.token = token;
    }
    
    public int getPosition() {
        return position;
    }
    
    public void setPosition(int pos) {
        this.position = pos;
    }
}
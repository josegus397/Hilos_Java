
package r5u3;
public class Runner {
    private String name;
    private int speed;

    public Runner(String name) {
        this.name = name;
        this.speed = (int) (Math.random() * 31);  // Velocidad aleatoria entre 0 y 30
    }

    public String getName() {
        return name;
    }

    public int getSpeed() {
        return speed;
    }
}

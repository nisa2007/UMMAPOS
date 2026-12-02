package tampilan;

import java.awt.Dimension;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.Scrollable;

/** Panel untuk isi JScrollPane yang mengikuti lebar viewport (tidak ada scroll horizontal). */
public class PanelGulir extends JPanel implements Scrollable {

    public PanelGulir() {
        setOpaque(false);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle area, int orientasi, int arah) {
        return 24;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle area, int orientasi, int arah) {
        return Math.max(40, area.height - 40);
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}

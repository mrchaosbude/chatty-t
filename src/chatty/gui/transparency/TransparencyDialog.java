
package chatty.gui.transparency;

import chatty.gui.GuiUtil;
import chatty.gui.MainGui;
import chatty.gui.components.admin.AdminDialog;
import chatty.gui.components.settings.SettingsUtil;
import chatty.util.dnd.DockContent;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JSlider;
import javax.swing.JToggleButton;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 *
 * @author tduva
 */
public class TransparencyDialog extends JDialog {
    
    private static TransparencyDialog instance;
    
    public static TransparencyDialog instance(MainGui main) {
        if (instance == null) {
            instance = new TransparencyDialog(main);
        }
        return instance;
    }
    
    public static DockContent selectedContent() {
        if (instance != null) {
            return (DockContent) instance.selection.getSelectedItem();
        }
        return null;
    }

    private final JComboBox<DockContent> selection = new JComboBox<>();
    private final JButton toggleButton = new JButton("Toggle Transparency");
    private final JCheckBox clickThroughNative = new JCheckBox("Click-through (Windows OS only)");
    private final JSlider colorTransparency = new JSlider(0, 100);
    private final JLabel colorTransparencyValue = new JLabel();
    private final JButton refreshButton = new JButton(new ImageIcon(AdminDialog.class.getResource("view-refresh.png")));
    private final JToggleButton toggleHelpButton = new JToggleButton("Help");
    private final JLabel help = new JLabel("<html><body style='width:320px;'>"+SettingsUtil.getInfo("info-transparency.html", null));
    private final JButton setHotkeyButton = new JButton("Set hotkey");
    
    private TransparencyDialog(MainGui main) {
        super(main);
        setTitle("Transparency");
        
        setLayout(new GridBagLayout());
        
        colorTransparency.setMajorTickSpacing(10);
        colorTransparency.setMinorTickSpacing(5);
        colorTransparency.setPaintTicks(true);
        colorTransparency.setPaintLabels(true);
        
        clickThroughNative.setToolTipText("The transparent window ignores any mouse clicks.");
        
        GridBagConstraints gbc;
        
        gbc = GuiUtil.makeGbc(0, 0, 1, 1);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        add(selection, gbc);
        add(refreshButton, GuiUtil.makeGbc(1, 0, 1, 1));
        add(toggleButton, GuiUtil.makeGbc(2, 0, 1, 1));
        add(clickThroughNative, GuiUtil.makeGbc(0, 1, 2, 1, GridBagConstraints.EAST));
        add(setHotkeyButton, GuiUtil.makeGbc(2, 1, 1, 1, GridBagConstraints.EAST));
        add(new JLabel("Window Background Transparency (%):"), GuiUtil.makeGbc(0, 2, 1, 1, GridBagConstraints.EAST));
        gbc = GuiUtil.makeGbc(1, 2, 2, 1);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        add(colorTransparency, gbc);
        add(colorTransparencyValue, GuiUtil.makeGbc(3, 2, 1, 1, GridBagConstraints.WEST));
        add(toggleHelpButton, GuiUtil.makeGbc(0, 10, 1, 1, GridBagConstraints.WEST));
        add(help, GuiUtil.makeGbc(0, 11, 3, 1, GridBagConstraints.WEST));
        help.setVisible(false);
        
        toggleButton.addActionListener(e -> {
            DockContent selectedContent = (DockContent) selection.getSelectedItem();
            if (selectedContent != null) {
                if (TransparencyManager.getCurrent() != selectedContent) {
                    TransparencyManager.setTransparent(selectedContent);
                }
                else {
                    TransparencyManager.toggleTransparent();
                }
            }
        });
        
        clickThroughNative.addItemListener(e -> {
            TransparencyManager.setClickThrough(clickThroughNative.isSelected());
        });
        
        colorTransparency.addChangeListener(new ChangeListener() {

            @Override
            public void stateChanged(ChangeEvent e) {
                int value = colorTransparency.getValue();
                updateColorTransparencyValue(value);
                if (!colorTransparency.getValueIsAdjusting()) {
                    TransparencyManager.setColorTransparency(value);
                }
            }

        });
        
        refreshButton.addActionListener(e -> {
            refresh();
        });
        
        toggleHelpButton.addActionListener(e -> {
            help.setVisible(toggleHelpButton.isSelected());
            pack();
        });
        
        setHotkeyButton.addActionListener(e -> {
            main.getSettingsDialog(s -> s.showSettings("editHotkey", "dialog.toggleTransparency"));
        });
        
        clickThroughNative.setSelected(TransparencyManager.getClickThrough());
        colorTransparency.setValue(TransparencyManager.getColorTransparency());
        updateColorTransparencyValue(colorTransparency.getValue());
    }

    private void updateColorTransparencyValue(int value) {
        colorTransparencyValue.setText(value+"%");
    }

    public void refresh() {
        selection.removeAllItems();
        selection.setRenderer(new DefaultListCellRenderer() {
            
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value != null) {
                    setText(((DockContent)value).getTitle());
                }
                return this;
            }
            
        });
        for (DockContent content : TransparencyManager.getEligible()) {
            selection.addItem(content);
        }
        if (TransparencyManager.getCurrent() == null) {
            selection.setSelectedItem(TransparencyManager.getCurrentById());
        }
        else {
            selection.setSelectedItem(TransparencyManager.getCurrent());
        }
        pack();
    }
    
}

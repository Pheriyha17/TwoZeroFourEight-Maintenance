package org.twozerofoureightgame.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import org.twozerofoureightgame.utility.Easing;

/**
 * Displays redesigned victory, game-over and other
 * game messages while preserving the original
 * fade animation and button functionality.
 */
public final class OverlayPanel extends JPanel{

    public static final long FADE_DURATION_NANOS=200000000L;

    private static final int TICK_INTERVAL_MILLISECONDS=16;

    private static final Color CARD_BACKGROUND=
        new Color(0xF8FAFC);

    private static final Color VICTORY_COLOR=
        new Color(0x15803D);

    private static final Color GAME_OVER_COLOR=
        new Color(0xB91C1C);

    private static final Color WARNING_COLOR=
        new Color(0xB45309);

    private static final Color GOLD_BACKGROUND=
        new Color(0xFEF3C7);

    private static final Color RED_BACKGROUND=
        new Color(0xFEE2E2);

    private static final Color DESCRIPTION_COLOR=
        new Color(0x475569);

    private static final Font MESSAGE_FONT=
        new Font("SansSerif",Font.BOLD,30);

    private static final Font DESCRIPTION_FONT=
        new Font("SansSerif",Font.PLAIN,15);

    private static final Font SYMBOL_FONT=
        new Font("SansSerif",Font.BOLD,38);

    private final JButton newGameButton=
        new JButton("New Game");

    private final JButton continueButton=
        new JButton("Continue");

    private final JPanel messageCard;

    private String message="";
    private boolean victory=false;
    private boolean gameOver=false;

    private float fadeAlpha=0f;
    private long animationStartNanos=0L;

    private final javax.swing.Timer fadeTimer;

    /**
     * Creates the redesigned overlay and button panel.
     */
    public OverlayPanel(){

        setOpaque(false);
        setLayout(new GridBagLayout());

        messageCard=new JPanel(new BorderLayout()){

            @Override
            protected void paintComponent(Graphics graphics){

                super.paintComponent(graphics);

                Graphics2D graphics2D=
                    (Graphics2D)graphics.create();

                graphics2D.setRenderingHints(
                    Theme.ANTIALIASED_RENDERING_HINTS
                );

                // Fade the message card into view
                graphics2D.setComposite(
                    Theme.alphaComposite(fadeAlpha)
                );

                // Rounded card background
                graphics2D.setColor(CARD_BACKGROUND);

                graphics2D.fillRoundRect(
                    0,0,getWidth(),getHeight(),24,24
                );

                Color accentColor=getAccentColor();

                // Coloured accent at the top
                graphics2D.setColor(accentColor);

                graphics2D.fillRoundRect(
                    0,0,getWidth(),8,8,8
                );

                int centerX=getWidth()/2;

                // Circular symbol background
                graphics2D.setColor(
                    gameOver?RED_BACKGROUND:GOLD_BACKGROUND
                );

                graphics2D.fillOval(
                    centerX-30,25,60,60
                );

                // Victory or game-over symbol
                graphics2D.setFont(SYMBOL_FONT);

                graphics2D.setColor(
                    victory?WARNING_COLOR:accentColor
                );

                String symbol=victory?"\u2605":
                    gameOver?"\u00D7":"!";

                drawCenteredText(
                    graphics2D,symbol,centerX,70
                );

                // Main heading
                graphics2D.setColor(accentColor);
                graphics2D.setFont(MESSAGE_FONT);

                String heading=victory?"Victory!":
                    gameOver?"Game Over":"Notice";

                drawCenteredText(
                    graphics2D,heading,centerX,125
                );

                // Supporting description
                graphics2D.setFont(DESCRIPTION_FONT);
                graphics2D.setColor(DESCRIPTION_COLOR);

                String description=victory?
                    "You reached the 2048 tile!":
                    gameOver?
                    "No more moves available.":
                    message;

                drawCenteredText(
                    graphics2D,description,centerX,160
                );

                String instruction=victory?
                    "Congratulations, keep going!":
                    gameOver?
                    "Start a new game and try again!":
                    "Start a new game to try again.";

                drawCenteredText(
                    graphics2D,instruction,centerX,187
                );

                graphics2D.dispose();
            }
        };

        messageCard.setOpaque(false);
        messageCard.setPreferredSize(
            new Dimension(360,270)
        );

        messageCard.setBorder(
            BorderFactory.createEmptyBorder(12,12,12,12)
        );

        // Keep the existing functional buttons
        JPanel buttonPanel=new JPanel(
            new FlowLayout(FlowLayout.CENTER,12,8)
        );

        buttonPanel.setOpaque(false);

        styleButton(newGameButton,Theme.ACCENT_COLOR);
        styleButton(continueButton,VICTORY_COLOR);

        buttonPanel.add(newGameButton);
        buttonPanel.add(continueButton);

        messageCard.add(buttonPanel,BorderLayout.SOUTH);

        add(messageCard);

        messageCard.setVisible(false);
        continueButton.setVisible(false);

        // Preserve the original fade timer
        fadeTimer=new javax.swing.Timer(
            TICK_INTERVAL_MILLISECONDS,
            new java.awt.event.ActionListener(){

                public void actionPerformed(
                    java.awt.event.ActionEvent event
                ){
                    tickFade();
                }
            }
        );

        fadeTimer.setRepeats(true);
    }

    /**
     * Returns the accent colour for the current message.
     */
    private Color getAccentColor(){

        if(victory){
            return VICTORY_COLOR;
        }

        if(gameOver){
            return GAME_OVER_COLOR;
        }

        return WARNING_COLOR;
    }

    /**
     * Draws text horizontally centred inside the card.
     */
    private void drawCenteredText(
        Graphics2D graphics2D,
        String text,
        int centerX,
        int y
    ){

        FontMetrics metrics=graphics2D.getFontMetrics();

        // Reduce the font size if a message is too wide.
        int availableWidth=messageCard.getWidth()-24;

        Font font=graphics2D.getFont();

        while(metrics.stringWidth(text)>availableWidth
                && font.getSize()>10){

            font=font.deriveFont(
                (float)(font.getSize()-1)
            );

            graphics2D.setFont(font);
            metrics=graphics2D.getFontMetrics();
        }

        int textWidth=metrics.stringWidth(text);

        graphics2D.drawString(
            text,centerX-textWidth/2,y
        );
    }

    /**
     * Styles an existing overlay button.
     */
    private void styleButton(
        JButton button,
        Color background
    ){

        button.setFont(Theme.BUTTON_FONT);
        button.setBackground(background);
        button.setForeground(Theme.BUTTON_TEXT_COLOR);

        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);

        button.setBorder(
            BorderFactory.createEmptyBorder(10,18,10,18)
        );
    }

    /**
     * Shows a game message and starts the fade animation.
     */
    public void showMessage(
        String message,
        boolean allowContinue
    ){

        this.message=message;

        // Identify the original controller messages.
        victory=allowContinue;

        gameOver="Game over".equalsIgnoreCase(
            message.trim()
        );

        continueButton.setVisible(false);

        newGameButton.setVisible(false);
        continueButton.setEnabled(false);

        messageCard.setVisible(true);

        fadeAlpha=0f;
        animationStartNanos=System.nanoTime();

        if(!fadeTimer.isRunning()){
            fadeTimer.start();
        }

        revalidate();
        repaint();
    }

    /**
     * Clears the message and stops the fade.
     */
    public void hideOverlay(){

        fadeTimer.stop();

        fadeAlpha=0f;
        message="";

        victory=false;
        gameOver=false;

        continueButton.setVisible(false);
        messageCard.setVisible(false);

        repaint();
    }

    /**
     * Reports whether an overlay message exists.
     */
    public boolean hasMessage(){
        return message.length()>0;
    }

    /**
     * Preserves the original fade-in behaviour.
     */
    private void tickFade(){

        long elapsed=
            System.nanoTime()-animationStartNanos;

        if(elapsed>=FADE_DURATION_NANOS){

            fadeAlpha=1f;

            fadeTimer.stop();

            newGameButton.setVisible(true);
            continueButton.setVisible(victory);
            continueButton.setEnabled(true);

            messageCard.revalidate();

            repaint();
            return;
        }

        fadeAlpha=Easing.easeOutCubic(
            (float)(
                (double)elapsed/
                (double)FADE_DURATION_NANOS
            )
        );

        repaint();
    }

    /**
     * Draws the darkened background overlay.
     */
    @Override
    protected void paintComponent(Graphics graphics){

        super.paintComponent(graphics);

        if(message.length()==0||fadeAlpha<=0f){
            return;
        }

        Graphics2D graphics2D=
            (Graphics2D)graphics.create();

        graphics2D.setRenderingHints(
            Theme.ANTIALIASED_RENDERING_HINTS
        );

        graphics2D.setComposite(
            Theme.alphaComposite(0.86f*fadeAlpha)
        );

        graphics2D.setColor(Theme.OVERLAY_COLOR);

        graphics2D.fillRect(
            0,0,getWidth(),getHeight()
        );

        graphics2D.dispose();
    }

    /**
     * Returns the original new game button.
     */
    public JButton getNewGameButton(){
        return newGameButton;
    }

    /**
     * Returns the original continue button.
     */
    public JButton getContinueButton(){
        return continueButton;
    }
}
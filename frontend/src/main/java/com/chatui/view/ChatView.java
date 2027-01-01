
package com.chatui.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import com.chatui.ChatApiClient;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import java.util.concurrent.CompletableFuture;

public class ChatView {

    private final BorderPane root = new BorderPane();
    private final VBox messages = new VBox(18);
    private final TextField messageInput = new TextField();
    private final ScrollPane scrollPane = new ScrollPane();
    private final ChatApiClient apiClient = new ChatApiClient();
    private String conversationId = null;
    private boolean requestInProgress = false;

    public ChatView() {
        root.getStyleClass().add("app-root");

        BorderPane chatPanel = new BorderPane();

        chatPanel.setTop(createHeader());
        chatPanel.setCenter(createChatArea());
        chatPanel.setBottom(createComposer());

        root.setLeft(createSidebar());
        root.setCenter(chatPanel);
    }

    public BorderPane getRoot() {
        return root;
    }

    // SIDEBAR
    private VBox createSidebar() {

        VBox sidebar = new VBox(24);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(255);
        sidebar.setPadding(new Insets(28, 18, 20, 18));

        Label logo = new Label("✳  AURA");
        logo.getStyleClass().add("logo");

        Label tagline = new Label("Your personal AI workspace");
        tagline.getStyleClass().add("muted-text");

        Button newChat = new Button("+  New conversation");
        newChat.getStyleClass().add("primary-button");
        newChat.setMaxWidth(Double.MAX_VALUE);
        newChat.setOnAction(e -> clearChat());

        Label recent = new Label("YOUR CONVERSATIONS");
        recent.getStyleClass().add("section-label");

        VBox history = new VBox(8);
        history.getChildren().addAll(
                historyItem("◈", "Getting started"),
                historyItem("⌘", "Java development"),
                historyItem("◇", "Project ideas")
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label status = new Label("●  AI ENGINE READY");
        status.getStyleClass().add("status-label");

        sidebar.getChildren().addAll(
                logo, tagline, newChat, recent, history,
                spacer, status
        );

        return sidebar;
    }

    private Button historyItem(String icon, String name) {
        Button item = new Button(icon + "   " + name);
        item.getStyleClass().add("history-item");
        item.setMaxWidth(Double.MAX_VALUE);
        item.setAlignment(Pos.CENTER_LEFT);
        return item;
    }

    // HEADER
    private HBox createHeader() {

        HBox header = new HBox();
        header.getStyleClass().add("header");
        header.setPadding(new Insets(20, 30, 20, 30));
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(5);

        Label title = new Label("New conversation");
        title.getStyleClass().add("header-title");

        Label subtitle = new Label("A space to think, create and explore.");
        subtitle.getStyleClass().add("muted-text");

        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label model = new Label("●  Llama 3.2");
        model.getStyleClass().add("model-label");

        header.getChildren().addAll(titleBox, spacer, model);

        return header;
    }

    // MAIN CHAT AREA
    private VBox createChatArea() {

        VBox container = new VBox();
        container.getStyleClass().add("chat-container");
        container.setPadding(new Insets(30, 55, 20, 55));

        messages.setAlignment(Pos.CENTER);
        messages.setFillWidth(true);
        messages.setPadding(new Insets(30));

        VBox welcome = createWelcome();

        messages.getChildren().add(welcome);

        scrollPane.setContent(messages);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.getStyleClass().add("chat-scroll");

        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        container.getChildren().add(scrollPane);

        return container;
    }

    private VBox createWelcome() {

        VBox welcome = new VBox(18);
        welcome.getStyleClass().add("welcome-content");
        welcome.setAlignment(Pos.CENTER);
        welcome.setMaxWidth(650);
        welcome.setPadding(new Insets(30));

        Label icon = new Label("✳");
        icon.getStyleClass().add("welcome-icon");

        Label heading = new Label("What are we exploring today?");
        heading.getStyleClass().add("welcome-title");

        Label description = new Label(
                "Ask questions, solve problems or turn an idea into something real."
        );
        description.getStyleClass().add("welcome-description");
        description.setWrapText(true);

        HBox cards = new HBox(12);
        cards.setAlignment(Pos.CENTER);

        cards.getChildren().addAll(
                featureCard("⌘", "Code", "Explore programming"),
                featureCard("✧", "Learn", "Understand new ideas"),
                featureCard("◇", "Create", "Build something new")
        );

        welcome.getChildren().addAll(
                icon, heading, description, cards
        );

        return welcome;
    }

    private VBox featureCard(String icon, String title, String description) {

        VBox card = new VBox(10);
        card.getStyleClass().add("feature-card");
        card.setAlignment(Pos.TOP_LEFT);
        card.setPadding(new Insets(18));
        card.setPrefWidth(175);
        card.setMinHeight(115);

        Label symbol = new Label(icon);
        symbol.getStyleClass().add("feature-icon");

        Label name = new Label(title);
        name.getStyleClass().add("feature-title");

        Label detail = new Label(description);
        detail.getStyleClass().add("muted-text");
        detail.setWrapText(true);

        card.getChildren().addAll(symbol, name, detail);

        return card;
    }

    // MESSAGE COMPOSER

    private HBox createComposer() {

        HBox outer = new HBox();
        outer.setPadding(new Insets(15, 55, 25, 55));
        outer.setAlignment(Pos.CENTER);

        VBox inputBox = new VBox(8);
        inputBox.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(inputBox, Priority.ALWAYS);

        HBox composer = new HBox(14);
        composer.getStyleClass().add("composer");
        composer.setAlignment(Pos.CENTER);
        composer.setPadding(new Insets(12, 16, 12, 20));
        composer.setMaxWidth(Double.MAX_VALUE);
        composer.setPrefHeight(65);
        composer.setMinHeight(65);

        messageInput.setPromptText("Ask anything...");
        messageInput.getStyleClass().add("message-input");
        messageInput.setPrefHeight(42);
        messageInput.setMinWidth(100);

        HBox.setHgrow(messageInput, Priority.ALWAYS);
        messageInput.setMaxWidth(Double.MAX_VALUE);

        Button send = new Button("↑");
        send.getStyleClass().add("send-button");

        send.setOnAction(e -> sendMessage());
        messageInput.setOnAction(e -> sendMessage());

        composer.getChildren().addAll(messageInput, send);

        Label hint = new Label("Enter to send");
        hint.getStyleClass().add("muted-text");

        inputBox.getChildren().addAll(composer, hint);

        outer.getChildren().add(inputBox);
        HBox.setHgrow(inputBox, Priority.ALWAYS);

        return outer;
    }



    private void sendMessage() {

        if (requestInProgress) {
            return;
        }

        String message = messageInput.getText().trim();

        if (message.isEmpty()) {
            return;
        }

        messages.getChildren().removeIf(
                node -> node.getStyleClass().contains("welcome-content")
        );

        messages.getChildren().add(createMessage(message, true));

        messageInput.clear();
        scrollToBottom();

        requestInProgress = true;
        messageInput.setDisable(true);

        String currentConversationId = conversationId;

        CompletableFuture
                .supplyAsync(() -> {
                    try {
                        return apiClient.sendMessage(
                                message,
                                currentConversationId
                        );
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                })
                .thenAccept(result -> Platform.runLater(() -> {

                    conversationId = result.conversationId();

                    appendAssistantMessage(result.answer());

                    requestInProgress = false;
                    messageInput.setDisable(false);
                    messageInput.requestFocus();
                }))
                .exceptionally(error -> {

                    Platform.runLater(() -> {
                        requestInProgress = false;
                        messageInput.setDisable(false);

                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setTitle("Connection Error");
                        alert.setHeaderText("Unable to contact AURA");
                        alert.setContentText(error.getCause() != null
                                ? error.getCause().getMessage()
                                : error.getMessage());
                        alert.showAndWait();
                    });

                    return null;
                });
    }

    // Reusable message component
    private HBox createMessage(String text, boolean isUser) {

        HBox row = new HBox(12);
        row.setMaxWidth(Double.MAX_VALUE);
        row.setAlignment(
                isUser ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT
        );

        VBox messageContainer = new VBox(6);
        messageContainer.setMaxWidth(600);

        Label sender = new Label(
                isUser ? "You" : "AURA"
        );
        sender.getStyleClass().add("message-sender");

        Label bubble = new Label(text);
        bubble.getStyleClass().add(
                isUser ? "user-bubble" : "ai-bubble"
        );
        bubble.setWrapText(true);
        bubble.setMaxWidth(600);

        Label time = new Label(
                java.time.LocalTime.now()
                        .format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a"))
        );
        time.getStyleClass().add("message-time");

        messageContainer.getChildren().addAll(
                sender, bubble, time
        );

        if (isUser) {
            row.getChildren().add(messageContainer);
        } else {
            Label avatar = new Label("✳");
            avatar.getStyleClass().add("ai-avatar");

            row.getChildren().addAll(
                    avatar, messageContainer
            );
        }

        return row;
    }

    // This will be called when the backend returns an AI response
    public void appendAssistantMessage(String response) {

        messages.getChildren().removeIf(
                node -> node.getStyleClass().contains("welcome-content")
        );

        messages.getChildren().add(
                createMessage(response, false)
        );

        scrollToBottom();
    }

    private void scrollToBottom() {
        javafx.application.Platform.runLater(() -> {
            scrollPane.setVvalue(1.0);
        });
    }


    public void loadConversation(String id) {

        if (requestInProgress || id == null || id.isBlank()) {
            return;
        }

        requestInProgress = true;

        CompletableFuture
                .supplyAsync(() -> {
                    try {
                        return apiClient.getHistory(id);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                })
                .thenAccept(history -> Platform.runLater(() -> {

                    conversationId = id;
                    messages.getChildren().clear();

                    if (history.isEmpty()) {
                        messages.getChildren().add(createWelcome());
                    } else {
                        for (ChatApiClient.ChatMessage message : history) {
                            messages.getChildren().add(
                                    createMessage(
                                            message.content(),
                                            message.role().equals("user")
                                    )
                            );
                        }
                    }

                    scrollToBottom();
                    requestInProgress = false;
                }))
                .exceptionally(error -> {
                    Platform.runLater(() -> {
                        requestInProgress = false;

                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setTitle("History Error");
                        alert.setHeaderText("Unable to load conversation history");
                        alert.setContentText(error.getCause() != null
                                ? error.getCause().getMessage()
                                : error.getMessage());
                        alert.showAndWait();
                    });

                    return null;
                });
    }

    private void clearChat() {

        if (requestInProgress) {
            return;
        }

        conversationId = null;

        messages.getChildren().clear();
        messages.getChildren().add(createWelcome());
    }
}

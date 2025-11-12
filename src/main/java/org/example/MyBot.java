package org.example;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class MyBot extends TelegramLongPollingBot {
    private final MyBotService service = new MyBotService();

    @Override
    public void onUpdateReceived(Update update) {
        try {
            if (update.hasMessage()) {
                if (update.getMessage().hasText()) {
                    handleText(update);
                } else if (update.getMessage().hasContact()) {
                    handleContact(update);
                } else if (update.getMessage().hasLocation()) {
                    handleLocation(update);
                }
            } else if (update.hasCallbackQuery()) {
                handleCallback(update);
            }
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private void handleText(Update update) throws TelegramApiException {
        String text = update.getMessage().getText();
        Long chatId = update.getMessage().getChatId();

        if (text.equals("/start")) {
            execute(service.requestContact(chatId));
        } else if (text.equalsIgnoreCase("🛒 Savatcha")) {
            execute(service.showCart(chatId));
        } else {
            execute(service.unknownCommand(chatId));
        }
    }

    private void handleContact(Update update) throws TelegramApiException {
        Long chatId = update.getMessage().getChatId();
        execute(service.intro(chatId));
        execute(service.mainMenu(chatId));
    }

    private void handleLocation(Update update) throws TelegramApiException {
        Long chatId = update.getMessage().getChatId();
        execute(service.showCategories(chatId));
    }

    private void handleCallback(Update update) throws TelegramApiException {
        String data = update.getCallbackQuery().getData();
        Long chatId = update.getCallbackQuery().getMessage().getChatId();

        if (data.startsWith("cat_")) {
            execute(service.showItemsByCategory(chatId, data));
        } else if (data.startsWith("food_")) {
            execute(service.addToCart(chatId, data));
        } else if (data.equals("cart_show")) {
            execute(service.showCart(chatId));
        } else if (data.equals("cart_clear")) {
            execute(service.clearCart(chatId));
        } else if (data.equals("cart_confirm")) {
            execute(service.confirmOrder(chatId));
        } else if (data.equals("buyurtmaID")) {
            execute(service.askForLocation(chatId));
        } else if (data.equals("sozlamalarID")) {
            execute(service.settings(chatId));
        } else {
            execute(service.unknownCommand(chatId));
        }
    }

    @Override
    public String getBotUsername() {
        return "oqtepanskiybot";
    }

    @Override
    public String getBotToken() {
        return "7765873576:AAG7QAVMXy5AyQpUNP0LXUdicl8Na-szqYg";
    }
}

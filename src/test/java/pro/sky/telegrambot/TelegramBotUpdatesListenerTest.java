package pro.sky.telegrambot;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import pro.sky.telegrambot.listener.TelegramBotUpdatesListener;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class TelegramBotUpdatesListenerTest {

    @Mock
    private TelegramBot telegramBot;

    @Mock
    private NotificationTaskRepository notificationTaskRepository;

    @InjectMocks
    private TelegramBotUpdatesListener listener;

    @Before
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void shouldProcessValidReminder() {
        // Arrange
        Update update = mock(Update.class);
        Message message = mock(Message.class);
        when(update.message()).thenReturn(message);
        when(message.text()).thenReturn("01.01.2022 20:00 Написать курсовую");
        when(message.chat().id()).thenReturn(123456L);

        // Act
        listener.processUserMessage(message);

        // Assert
        verify(notificationTaskRepository, times(1)).save(any(NotificationTask.class));
        ArgumentCaptor<SendMessage> captor = ArgumentCaptor.forClass(SendMessage.class);
        verify(telegramBot, times(1)).execute(captor.capture());
        assertThat(captor.getValue().getMethod())
                .isEqualTo("Напоминание сохранено: 01.01.2022 20:00, \"Написать курсовую\"");
    }

    @Test
    public void shouldIgnoreInvalidMessage() {
        // Arrange
        Update update = mock(Update.class);
        Message message = mock(Message.class);
        when(update.message()).thenReturn(message);
        when(message.text()).thenReturn("Некорректное сообщение");
        when(message.chat().id()).thenReturn(123456L);

        // Act
        listener.processUserMessage(message);

        // Assert
        verify(notificationTaskRepository, never()).save(any(NotificationTask.class));
    }

    @Test(expected = IllegalStateException.class)
    public void shouldThrowOnParsingError() {
        // Arrange
        Update update = mock(Update.class);
        Message message = mock(Message.class);
        when(update.message()).thenReturn(message);
        when(message.text()).thenReturn("01.01.2022 20:00 Некорректный текст напоминания"); // Здесь допущена ошибка в тексте

        // Act & Assert
        listener.processUserMessage(message);
    }

    @Test
    public void shouldSendErrorWhenSaveFails() {
        // Arrange
        Update update = mock(Update.class);
        Message message = mock(Message.class);
        when(update.message()).thenReturn(message);
        when(message.text()).thenReturn("01.01.2022 20:00 Написать курсовую");
        when(message.chat().id()).thenReturn(123456L);
        doThrow(new RuntimeException("Failed to save")).when(notificationTaskRepository).save(any(NotificationTask.class));

        // Act
        listener.processUserMessage(message);

        // Assert
        verify(notificationTaskRepository, times(1)).save(any(NotificationTask.class));
        ArgumentCaptor<SendMessage> captor = ArgumentCaptor.forClass(SendMessage.class);
        verify(telegramBot, times(1)).execute(captor.capture());
        assertThat(captor.getValue().getMethod())
                .isEqualTo("Что-то пошло не так при сохранении напоминания.");
    }
}

package pro.sky.telegrambot.scheduler;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;
import pro.sky.telegrambot.sender.NotificationSenderService;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class ScheduledTasks {

    private final NotificationSenderService senderService;

    private final NotificationTaskRepository notificationTaskRepository;

    private final TelegramBot telegramBot;

    @Autowired
    public ScheduledTasks(NotificationSenderService senderService, NotificationTaskRepository notificationTaskRepository, TelegramBot telegramBot) {
        this.senderService = senderService;
        this.notificationTaskRepository = notificationTaskRepository;
        this.telegramBot = telegramBot;
    }

    // Планируется выполнение задачи каждую минуту
    @Scheduled(cron = "0 */1 * * * ?")
    public void runNotificationJob() {
        senderService.sendNotifications();
    }
    // Cron-выражение: выполняется каждую минуту
    @Scheduled(cron = "0 */1 * * * ?")
    public void checkNotifications() {
        LocalDateTime nowTruncated = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        List<NotificationTask> tasksForNow = notificationTaskRepository.findByScheduledTime(nowTruncated);

        for (NotificationTask task : tasksForNow) {
            SendMessage request = new SendMessage(task.getChatId(), task.getMessageText());
            telegramBot.execute(request);
        }
    }
}



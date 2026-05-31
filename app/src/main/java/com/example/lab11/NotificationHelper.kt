package com.example.lab11

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import android.widget.RemoteViews
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import androidx.core.app.Person
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "break_reminder_channel"

        const val NOTIFICATION_ID = 1
        const val PROGRESS_NOTIFICATION_ID = 2
        const val GROUP_SUMMARY_NOTIFICATION_ID = 300
        private const val GROUP_NOTIFICATION_BASE_ID = 301
        private const val REQUEST_CODE_GROUP = 105
        const val CUSTOM_NOTIFICATION_ID = 400
        private const val REQUEST_CODE_CUSTOM_NOTIFICATION = 106
        private const val REQUEST_CODE_CUSTOM_SNOOZE = 107
        private const val REQUEST_CODE_CUSTOM_CLOSE = 108
        const val MESSAGING_NOTIFICATION_ID = 500
        private const val REQUEST_CODE_MESSAGING = 109

        private const val GROUP_KEY_REMINDERS = "com.example.lab11.BREAK_REMINDERS_GROUP"

        const val ACTION_SKIP = "action_skip"
        const val ACTION_SNOOZE = "action_snooze"

        private const val REQUEST_CODE_SKIP = 100
        private const val REQUEST_CODE_SNOOZE = 101
        private const val REQUEST_CODE_NOTIFICATION = 102
        private const val REQUEST_CODE_ALARM = 103
        private const val REQUEST_CODE_PROGRESS = 104
    }

    private fun canPostNotifications(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showBreakReminder() {
        if (!canPostNotifications()) {
            return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_NOTIFICATION,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val skipIntent = Intent(context, NotificationReceiver::class.java).apply {
            action = ACTION_SKIP
        }

        val skipPendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_SKIP,
            skipIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val snoozeIntent = Intent(context, NotificationReceiver::class.java).apply {
            action = ACTION_SNOOZE
        }

        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_SNOOZE,
            snoozeIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_break)
            .setContentTitle("Время перерыва!")
            .setContentText("Вы работали достаточно. Пора отдохнуть 5 минут.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .addAction(R.drawable.ic_skip, "Пропустить", skipPendingIntent)
            .addAction(R.drawable.ic_snooze, "Отложить", snoozePendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    fun showProgressNotification() {
        if (!canPostNotifications()) {
            return
        }

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_PROGRESS,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        Thread {
            for (progress in 0..100 step 10) {
                val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_break)
                    .setContentTitle("Загрузка файла")
                    .setContentText("Выполнено: $progress%")
                    .setContentIntent(openAppPendingIntent)
                    .setPriority(NotificationCompat.PRIORITY_LOW)
                    .setOnlyAlertOnce(true)
                    .setOngoing(true)
                    .setProgress(100, progress, false)
                    .build()

                notificationManager.notify(PROGRESS_NOTIFICATION_ID, notification)

                try {
                    Thread.sleep(500)
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }
            }

            val completedNotification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_break)
                .setContentTitle("Загрузка завершена")
                .setContentText("Файл успешно загружен")
                .setContentIntent(openAppPendingIntent)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setOnlyAlertOnce(true)
                .setOngoing(false)
                .setAutoCancel(true)
                .setProgress(0, 0, false)
                .build()

            notificationManager.notify(PROGRESS_NOTIFICATION_ID, completedNotification)

            Handler(Looper.getMainLooper()).postDelayed({
                notificationManager.cancel(PROGRESS_NOTIFICATION_ID)
            }, 2000)
        }.start()
    }
    fun showGroupedNotifications() {
        if (!canPostNotifications()) {
            return
        }

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_GROUP,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val unreadNotifications = listOf(
            "Пора сделать перерыв после работы",
            "Не забудьте размяться",
            "Выпейте воды и отдохните 5 минут"
        )

        unreadNotifications.forEachIndexed { index, message ->
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_break)
                .setContentTitle("Новое напоминание #${index + 1}")
                .setContentText(message)
                .setContentIntent(openAppPendingIntent)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setGroup(GROUP_KEY_REMINDERS)
                .setAutoCancel(true)
                .build()

            notificationManager.notify(
                GROUP_NOTIFICATION_BASE_ID + index,
                notification
            )
        }

        val summaryNotification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_break)
            .setContentTitle("${unreadNotifications.size} непрочитанных уведомления")
            .setContentText("Напоминания о работе и отдыхе")
            .setContentIntent(openAppPendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setGroup(GROUP_KEY_REMINDERS)
            .setGroupSummary(true)
            .setStyle(
                NotificationCompat.InboxStyle()
                    .setBigContentTitle("${unreadNotifications.size} непрочитанных уведомления")
                    .addLine("Пора сделать перерыв после работы")
                    .addLine("Не забудьте размяться")
                    .addLine("Выпейте воды и отдохните 5 минут")
                    .setSummaryText("Lab11")
            )
            .setAutoCancel(true)
            .build()

        notificationManager.notify(
            GROUP_SUMMARY_NOTIFICATION_ID,
            summaryNotification
        )
    }
    fun scheduleReminder(delayMinutes: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, ReminderReceiver::class.java)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_ALARM,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val triggerTime = System.currentTimeMillis() + delayMinutes * 60 * 1000

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        }
    }

    fun showCustomNotification() {
        if (!canPostNotifications()) {
            return
        }

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_CUSTOM_NOTIFICATION,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val snoozeIntent = Intent(context, NotificationReceiver::class.java).apply {
            action = ACTION_SNOOZE
        }

        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_CUSTOM_SNOOZE,
            snoozeIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val closeIntent = Intent(context, NotificationReceiver::class.java).apply {
            action = ACTION_SKIP
        }

        val closePendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_CUSTOM_CLOSE,
            closeIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val collapsedView = RemoteViews(
            context.packageName,
            R.layout.notification_custom_collapsed
        )

        collapsedView.setImageViewResource(
            R.id.custom_notification_image,
            R.drawable.ic_break
        )

        collapsedView.setTextViewText(
            R.id.custom_notification_title,
            "Перерыв по расписанию"
        )

        collapsedView.setTextViewText(
            R.id.custom_notification_text,
            "Раскройте уведомление для действий"
        )

        val expandedView = RemoteViews(
            context.packageName,
            R.layout.notification_custom_expanded
        )

        expandedView.setImageViewResource(
            R.id.custom_notification_big_image,
            R.drawable.ic_break
        )

        expandedView.setTextViewText(
            R.id.custom_notification_big_title,
            "Время восстановиться"
        )

        expandedView.setTextViewText(
            R.id.custom_notification_big_text,
            "Сделайте короткий перерыв: встаньте, выпейте воды и отдохните 5 минут."
        )

        expandedView.setOnClickPendingIntent(
            R.id.button_snooze_custom,
            snoozePendingIntent
        )

        expandedView.setOnClickPendingIntent(
            R.id.button_close_custom,
            closePendingIntent
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_break)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(collapsedView)
            .setCustomBigContentView(expandedView)
            .setContentIntent(openAppPendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(CUSTOM_NOTIFICATION_ID, notification)
    }

    private fun drawableToBitmap(drawableResId: Int): Bitmap {
        val drawable = ContextCompat.getDrawable(context, drawableResId)
            ?: ColorDrawable(android.graphics.Color.LTGRAY)

        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return drawable.bitmap
        }

        val width = if (drawable.intrinsicWidth > 0) {
            drawable.intrinsicWidth
        } else {
            240
        }

        val height = if (drawable.intrinsicHeight > 0) {
            drawable.intrinsicHeight
        } else {
            160
        }

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)

        return bitmap
    }

    private fun createImageAttachmentUri(): Uri {
        val bitmap = drawableToBitmap(R.drawable.chat_attachment)

        val imagesDir = File(context.cacheDir, "notification_images")
        if (!imagesDir.exists()) {
            imagesDir.mkdirs()
        }

        val imageFile = File(imagesDir, "chat_attachment.png")

        FileOutputStream(imageFile).use { outputStream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
        }

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )
    }

    fun showMessagingNotificationWithImage() {
        if (!canPostNotifications()) {
            return
        }

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_MESSAGING,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val imageUri = createImageAttachmentUri()

        val user = Person.Builder()
            .setName("Вы")
            .build()

        val bot = Person.Builder()
            .setName("Break Bot")
            .setIcon(androidx.core.graphics.drawable.IconCompat.createWithResource(context, R.drawable.ic_break))
            .build()

        val now = System.currentTimeMillis()

        val imageMessage = NotificationCompat.MessagingStyle.Message(
            "Вот изображение с напоминанием о перерыве",
            now - 30_000,
            bot
        ).setData("image/png", imageUri)

        val messagingStyle = NotificationCompat.MessagingStyle(user)
            .setConversationTitle("Чат напоминаний")
            .addMessage("Привет! Ты давно работаешь без паузы.", now - 90_000, bot)
            .addMessage("Понял, сейчас закончу задачу.", now - 60_000, user)
            .addMessage(imageMessage)
            .addMessage("Сделай короткий перерыв на 5 минут.", now, bot)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_break)
            .setContentTitle("Чат напоминаний")
            .setContentText("Новое сообщение с изображением")
            .setStyle(messagingStyle)
            .setContentIntent(openAppPendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(MESSAGING_NOTIFICATION_ID, notification)
    }

}
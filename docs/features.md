# Kropi in detail

🇬🇧 English · [🇵🇱 Polski](features.pl.md)

Part of [Kropi](../README.md).

## The plan

Kropi takes your goal, your drinking hours and the size of your glass, and splits what is missing into equal portions with times. A reminder then reads like this:

> **💧 Seriously, is it that hard?**
> Drink 250 ml at 15:40 — and 8× more by 22:00, and the 2 500 ml goal will be done.

- When little time is left, the portions grow, up to 500 ml each and at least 20 minutes apart. What does not fit is left for tomorrow: kidneys clear about 0.8–1 litre an hour, so more at once does not help.
- The expanded notification shows the whole schedule, how you compare with the plan, and the time since your last sip.
- One button logs exactly the next planned portion. The other one, **In 20 min**, puts the reminder off.

### Your real hours

Kropi remembers when you really drink and moves the portions there. The same goal for two different people:

```text
early bird   08:00  08:30  09:00  12:00  13:00  17:30
night owl    09:20  16:30  18:30  19:00  19:30  20:15
```

The first portion never comes later than it would in an even schedule, so that "I only drink in the evening" does not become permanent. If you prefer an even rhythm, turn off **A plan for your hours** in the settings.

## Widgets

| Widget | Size | What it does |
|---|---|---|
| Main | 2×1 to 4×4 | Shows as much as fits: a ring with the mascot, a bar with two buttons, a tile with the plan and four buttons, and on a taller tile also the chart of the day |
| Pour a glass | 1×1 | One tap logs a glass of water |
| Weekly | 4×2 | Seven days as bars, the average and the streak; a tap opens the history |

- **Chart of the day.** Every step is one sip with its volume. The dashed line is the plan, so you see at once whether you are above it or below.
- **Two fields with the plan.** On the left, how much you should have drunk by now, or, when you are behind, how much is missing, in orange from two glasses behind. On the right, the next portion and its time, with a bar that shows how long you can still wait, or "now" when you are behind. In the app it is a button that logs that portion at once.
- **Your own buttons.** Long-press the widget and choose **Configure**. Each of the four buttons can log its own drink and amount, for example a 200 ml coffee.
- **The same buttons in the app.** The home screen shows the buttons of the main widget in the same order, and the same row of drinks. With several widgets, the setup saved last counts. Hold a button or choose **Change buttons** to change it; a widget with the same setup changes together with the app.
- **Other drinks and earlier sips.** The row under the buttons chooses the drink for the next tap. **＋ wpis** (entry) opens the full editor.
- **Corrections.** The arrow undoes the last entry and for 10 seconds turns into restore. A tap on the chart opens today's entries.
- **Colours.** Kropi's own palette, light or dark like the system, the same palette always dark, or Material You from your wallpaper (Android 12 or newer). The app is light or dark like the phone, or as you choose in **Settings > Appearance**.
- **Settings that survive.** Buttons and colours stay in Kropi after you remove a widget, and the backup includes them. The next widget of the same kind starts from them. **Forget the saved setup** in the **Widget** tab clears them.

The numbers and the chart move smoothly to a new value, also after water logged from a notification or the tile. At midnight the widget starts again from zero.

## Other quick ways to log water

- **Quick Settings tile.** Edit the tiles in the pull-down panel and add Kropi. One tap logs a glass; on Android 10 or newer the tile also shows the balance of the day.
- **Shortcuts.** Long-press the app icon and choose **Glass** or **500 ml**.
- **An NFC sticker** on a mug or a bottle, at least NTAG213. In the settings tap **Program a tag**, choose the drink and the amount, and hold the phone against the sticker. From then on a touch logs that drink. Two touches of the same sticker within 6 seconds count once.
- **A link.** The sticker holds an ordinary address, `kropi://add?ml=250&drink=COFFEE`. Another app can also add `at`, the time in milliseconds up to 31 days back, and `note`, up to 60 characters.

## The goal

The goal is about drinks only, not the water in food. It starts from 28 ml per kilogram of body weight, based on the recommendations of EFSA and NASEM. Physical activity adds 4 or 8 ml per kilogram, and heat up to 7 ml. The result stays between 1,200 and 4,000 ml and within 300 ml per hour of your drinking window. The settings show every component. With Health Connect, your last weight and the average steps of the week can replace the values entered by hand. You can also set your own number.

The automatic goal then follows the day:

| What | How it changes the goal |
|---|---|
| Heat | Uses the forecast high from Homebrew Weather: nothing below 24 °C, the full amount from 32 °C. Without that app, or with a forecast older than 36 hours, the temperature chosen by hand counts. |
| Workouts from Health Connect | About 600 ml per hour, for sessions of 15 minutes or longer, up to 1,800 ml a day |
| More movement than usual | About 60 ml per extra 1,000 steps or 0.8 ml per extra kilocalorie, whichever gives more, up to 600 ml. "Usual" is your average of the last week, and workouts are not counted twice. |
| Alcohol | Half of its volume, up to 600 ml |
| Your answers to "How are you today?" | At most 10% up or down, from the next day |

**How are you today?** Once a day, from noon, Kropi asks about the colour of your urine; pale yellow means well hydrated. A dark colour although you drank at least 85% of the goal raises it by 3%. A very pale colour for the third time in a row lowers it by 3%. A dark colour on a day when you drank too little changes nothing: the amount was wrong, not the goal.

## Reminders

Besides the planned portions, Kropi can remind you:

- **Before your usual gap.** It looks at the last three weeks, finds the hours in which you usually do not drink, and speaks up shortly before them. It needs at least 7 days with entries.
- **After coffee or tea,** if you have not had water within 20 minutes. You turn this on in the settings.
- **After you come home,** when the phone joins your home Wi-Fi, at most once in 3 hours. You choose the network in the settings. Android shows its name only with the location permission, and some phones need it "all the time".
- **After a workout** from Health Connect, with an amount, once you turn it on.
- **When a streak of 3 days or more is at risk,** in the last two hours of your drinking window.

After the last drinking hour comes a summary of the day: the balance, the number of sips, the streak and a comment. On Sunday evening comes a summary of the week: days with the goal, the average compared with the week before, regularity, the best day and one tip from your own data, such as "you drink the least between 14:00 and 16:00". It covers the last seven finished days, so an unfinished Sunday does not lower the result.

In Do Not Disturb the reminders wait and come afterwards. With **Quiet during meetings** on, they also wait for the end of a meeting. Kropi reads the calendar only on the phone and only with your consent.

## Two characters

The supportive Kropi talks like a friend after a workout. The snarky one does not:

> Four hours without water. Your kidneys just filed for unpaid leave.

It has three levels: **Gentle**, **Normal** and **Savage**. The last one is uncensored, so it is never on unless you choose it. The line depends on how far you are from the goal and how long you have not drunk. The numbers and the plan are always the same; only the tone changes, also in the app.

## Drinks

| Water | Tea | Milk | Juice | Coffee | Soda | Alcohol |
|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| 100% | 90% | 90% | 85% | 80% | 70% | 0% |

- Above about 400 mg of caffeine a day, the limit given by EFSA, further coffee and tea count only half as much.
- To count every drink in full, turn off **Net hydration** in the settings.
- Each drink remembers your usual portion.
- **＋ Add entry** adds a sip from today or yesterday, at any hour and with a note. For an older day, tap it in the calendar in the history.
- Swipe an entry in today's list to the left to delete it. For a moment you can still restore it.

## History

- **Calendar.** Every day of the month is coloured by how much of the goal you reached. Tap a day to see, correct or add its sips.
- **Trends.** This week compared with the last one, the time of your first glass, the hours in which you drink the most and the least, and your best days of the week. Today is left out, because it is not over.
- **Regularity.** In how many two-hour windows you drank anything, and your longest gap. Kropi warns you when you drink more than a litre within an hour.
- **Streak with shields.** You start with one shield and get another for every 7 days in a row, up to two. A missed day uses up a shield instead of ending the streak.
- **Export to CSV.** Whole days, or single entries with the drink and the note. It needs no access to your files.

## Backups

- Kropi saves a copy every day in `Download/Kropi/Kopie/Automatyczne` and keeps the last 14. **Save backup** makes one right away, in `Download/Kropi/Kopie`.
- Make a copy before you uninstall the app. After installing it again choose **Restore from file…**, because Android does not show a new installation the files of the old one.
- The same button also reads the CSV exported from the history and adds the missing days.
- On Android 8 and 9 the copies are kept in the app's own folder and disappear together with the app, so copy them elsewhere first.

## Where to change what

| Where | What for |
|---|---|
| Permission for notifications | Reminders with the plan, the summaries, and news about a new version (in the version from GitHub) |
| Settings → **Daily goal** | Weight, activity and temperature, or your own number |
| Settings → **Active drinking hours** | Reminders only when you want them |
| Settings → **Notification tone** | Supportive or snarky, in three levels |
| **Widget** tab, or a long press on the home screen | Adding a widget |
| Quick Settings → edit the tiles | Water from the pull-down panel |
| Settings → **No battery restrictions** | Reminders on time, mostly on Xiaomi, POCO and Samsung |

## Accessibility and animations

Buttons have descriptions for TalkBack. Each tab remembers where you left it, and a tap on the active tab takes you back to the top. When you reach the goal, the ring lights up and confetti falls. All animations are off when **Remove animations** is on in the system settings.

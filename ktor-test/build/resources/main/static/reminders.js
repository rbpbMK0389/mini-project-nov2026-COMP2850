// Reads the reminder rows off the page and fires a browser notification
// when (class start time - chosen minutes) is reached.

const DAYS = { SUNDAY: 0, MONDAY: 1, TUESDAY: 2, WEDNESDAY: 3, THURSDAY: 4, FRIDAY: 5, SATURDAY: 6 };
const fired = new Set(); // so each class only notifies once per day

const enableBtn = document.getElementById("enable-notifications");
const testBtn = document.getElementById("test-notification");
const statusEl = document.getElementById("notif-status");

function showStatus() {
    if (!("Notification" in window)) {
        statusEl.textContent = "This browser doesn't support notifications.";
        return;
    }
    statusEl.textContent = "Notifications: " + Notification.permission;
}

enableBtn.addEventListener("click", () => {
    Notification.requestPermission().then(showStatus);
});

testBtn.addEventListener("click", () => {
    if (Notification.permission === "granted") {
        new Notification("Test reminder", { body: "Notifications are working." });
    } else {
        showStatus();
    }
});

function checkReminders() {
    if (!("Notification" in window) || Notification.permission !== "granted") return;

    const now = new Date();

    document.querySelectorAll(".reminder-row").forEach(row => {
        const minutes = parseInt(row.dataset.minutes, 10);
        if (isNaN(minutes)) return;                           // no reminder chosen
        if (DAYS[row.dataset.day] !== now.getDay()) return;   // not a class today

        const [h, m] = row.dataset.start.split(":").map(Number);
        const start = new Date(now);
        start.setHours(h, m, 0, 0);
        const remindAt = new Date(start.getTime() - minutes * 60000);

        const id = row.dataset.key + now.toDateString();
        if (now >= remindAt && now < start && !fired.has(id)) {
            fired.add(id);
            const minsLeft = Math.ceil((start - now) / 60000);
            new Notification(row.dataset.title + " in " + minsLeft + " min", {
                body: "Starts at " + row.dataset.start + " in " + row.dataset.room
            });
        }
    });
}

showStatus();
checkReminders();
setInterval(checkReminders, 15000); // check every 15 seconds
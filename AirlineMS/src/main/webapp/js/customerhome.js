document.addEventListener("DOMContentLoaded", () => {
    const dateInput = document.getElementById("date");
    const timeInput = document.getElementById("time");
    const formattedTimeDiv = document.getElementById("formattedTime");

    // Set min date dynamically
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    dateInput.min = tomorrow.toISOString().split("T")[0];

    // Show selected time in 12-hour format with AM/PM
    timeInput.addEventListener("change", () => {
        const [hourStr, minute] = timeInput.value.split(":");
        let hour = parseInt(hourStr, 10);
        const ampm = hour >= 12 ? "PM" : "AM";
        hour = hour % 12 || 12;
        formattedTimeDiv.textContent = `Selected Time: ${hour}:${minute} ${ampm}`;
    });

    const form = document.getElementById("flightSearchForm");
    form.addEventListener("submit", function (e) {
        const selectedDate = new Date(dateInput.value);
        const minDate = new Date(dateInput.min);
        if (selectedDate < minDate) {
            alert("Please select a travel date after today.");
            e.preventDefault();
        }
    });
});

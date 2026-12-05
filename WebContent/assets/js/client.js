(function () {
    "use strict";

    var DAY_MS = 24 * 60 * 60 * 1000;

    function setupVehicleFilters() {
        var form = document.querySelector("[data-vehicle-filters]");
        if (!form) {
            return;
        }

        var submitButton = form.querySelector("[data-submit-button]");
        var autoSubmitControls = form.querySelectorAll("[data-auto-submit]");

        function submitForm() {
            if (typeof form.requestSubmit === "function") {
                form.requestSubmit();
            } else {
                form.submit();
            }
        }

        Array.prototype.forEach.call(autoSubmitControls, function (control) {
            control.addEventListener("change", submitForm);
        });

        form.addEventListener("submit", function () {
            if (!submitButton) {
                return;
            }
            submitButton.disabled = true;
            submitButton.textContent = "Searching...";
        });

        window.addEventListener("pageshow", function () {
            if (!submitButton) {
                return;
            }
            submitButton.disabled = false;
            submitButton.textContent = "Search";
        });
    }

    function parseDateInput(value) {
        if (!value) {
            return null;
        }
        var parts = value.split("-");
        if (parts.length !== 3) {
            return null;
        }
        var date = new Date(
            Number(parts[0]),
            Number(parts[1]) - 1,
            Number(parts[2])
        );
        return isNaN(date.getTime()) ? null : date;
    }

    function setupBookingForm() {
        var form = document.querySelector("[data-booking-form]");
        if (!form) {
            return;
        }

        var dailyRate = parseFloat(form.getAttribute("data-daily-rate"));
        var pickupInput = form.querySelector("[data-booking-pickup]");
        var returnInput = form.querySelector("[data-booking-return]");
        var totalOutput = form.querySelector("[data-booking-total]");
        var durationOutput = form.querySelector("[data-booking-duration]");

        if (!pickupInput || !returnInput || isNaN(dailyRate)) {
            return;
        }

        function updateEstimate() {
            var pickup = parseDateInput(pickupInput.value);
            var returnDate = parseDateInput(returnInput.value);
            var days = 0;

            if (pickup && returnDate) {
                days = Math.round((returnDate.getTime() - pickup.getTime()) / DAY_MS);
            }

            if (days > 0) {
                if (totalOutput) {
                    totalOutput.textContent = "TND " + (dailyRate * days).toFixed(2);
                }
                if (durationOutput) {
                    durationOutput.textContent = days + (days === 1 ? " day selected" : " days selected");
                }
            } else {
                if (totalOutput) {
                    totalOutput.textContent = "\u2014";
                }
                if (durationOutput) {
                    durationOutput.textContent = "Select both dates";
                }
            }
        }

        function syncMinDate() {
            var pickup = parseDateInput(pickupInput.value);
            if (!pickup) {
                return;
            }
            var next = new Date(pickup.getTime() + DAY_MS);
            var month = String(next.getMonth() + 1).padStart(2, "0");
            var day = String(next.getDate()).padStart(2, "0");
            returnInput.min = next.getFullYear() + "-" + month + "-" + day;
        }

        pickupInput.addEventListener("change", function () {
            syncMinDate();
            updateEstimate();
        });
        returnInput.addEventListener("change", updateEstimate);
        updateEstimate();
    }

    function setupConfirmationForms() {
        var forms = document.querySelectorAll("[data-confirm]");
        Array.prototype.forEach.call(forms, function (form) {
            form.addEventListener("submit", function (event) {
                var message = form.getAttribute("data-confirm");
                if (message && !window.confirm(message)) {
                    event.preventDefault();
                }
            });
        });
    }

    function setupImageFallbacks() {
        var images = document.querySelectorAll("img[data-fallback-src]");
        Array.prototype.forEach.call(images, function (img) {
            function applyFallback() {
                var fallback = img.getAttribute("data-fallback-src");
                if (!fallback || img.getAttribute("data-fallback-applied") === "true") {
                    return;
                }
                img.setAttribute("data-fallback-applied", "true");
                img.src = fallback;
                var cls = img.getAttribute("data-fallback-class");
                if (cls) {
                    img.classList.add(cls);
                }
            }

            img.addEventListener("error", applyFallback);
            if (img.complete && img.naturalWidth === 0) {
                applyFallback();
            }
        });
    }

    setupVehicleFilters();
    setupBookingForm();
    setupConfirmationForms();
    setupImageFallbacks();
})();

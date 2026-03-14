document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll(".delete-form").forEach(function (form) {
        form.addEventListener("submit", function (event) {
            const ok = window.confirm("Delete this job application?");
            if (!ok) {
                event.preventDefault();
            }
        });
    });
});

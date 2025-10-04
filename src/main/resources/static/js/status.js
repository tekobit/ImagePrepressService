document.addEventListener('DOMContentLoaded', () => {
    const taskId = document.body.dataset.taskId;

    const statusTextElement = document.getElementById('task-status-text');
    const statusIconElement = document.getElementById('status-icon');
    const messageElement = document.getElementById('task-message');
    const progressBarElement = document.getElementById('progress-bar');
    const progressTextElement = document.getElementById('task-progress-text');
    const progressPercentageElement = document.getElementById('progress-percentage');
    const resultContainer = document.getElementById('result-link-container');

    let intervalId;

    function updateAppearance(status) {
        statusIconElement.className = 'fas';
        progressBarElement.classList.remove('in-progress', 'completed', 'error');

        switch (status) {
            case 'IN_PROGRESS':
                statusIconElement.classList.add('fa-spinner', 'status-in-progress');
                progressBarElement.classList.add('in-progress');
                break;
            case 'COMPLETED':
                statusIconElement.classList.add('fa-check-circle', 'status-completed');
                progressBarElement.classList.add('completed');
                break;
            case 'ERROR':
                statusIconElement.classList.add('fa-times-circle', 'status-error');
                progressBarElement.classList.add('error');
                break;
            case 'PENDING':
            default:
                statusIconElement.classList.add('fa-clock', 'status-pending');
                break;
        }
    }

    async function checkStatus() {
        try {
            const response = await fetch(`/api/status/${taskId}`);

            if (!response.ok) {
                statusTextElement.textContent = 'ОШИБКА';
                messageElement.textContent = 'Задача с таким ID не найдена или произошла ошибка сервера';
                updateAppearance('ERROR');
                clearInterval(intervalId);
                return;
            }

            const data = await response.json();

            statusTextElement.textContent = data.status;
            messageElement.textContent = data.message || '...';

            updateAppearance(data.status);

            let progressPercent = 0;
            if (data.totalFiles > 0) {
                progressTextElement.textContent = `${data.processedFiles} из ${data.totalFiles}`;
                progressPercent = Math.round((data.processedFiles / data.totalFiles) * 100);
            } else {
                progressTextElement.textContent = `0 / 0`;
            }

            progressBarElement.style.width = progressPercent + '%';
            progressPercentageElement.textContent = progressPercent + '%';

            if (data.status === 'COMPLETED' || data.status === 'ERROR') {
                clearInterval(intervalId);

                if (data.status === 'COMPLETED') {
                    const downloadUrl = `/tasks/${taskId}/result`;
                    const link = resultContainer.querySelector('a');
                    link.href = downloadUrl;
                    resultContainer.style.display = 'block';
                }
            }
        } catch (error) {
            console.error('error while checking status:', error);
            statusTextElement.textContent = 'Критическая ошибка';
            messageElement.textContent = 'Не удалось получить статус. Проверьте консоль.';
            updateAppearance('ERROR');
            clearInterval(intervalId);
        }
    }

    intervalId = setInterval(checkStatus, 1000);

    checkStatus();
});
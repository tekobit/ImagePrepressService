document.addEventListener('DOMContentLoaded', function() {


    const orientationTranslations = {
        'AUTO': 'Автоматически',
        'PORTRAIT': 'Книжная',
        'LANDSCAPE': 'Альбомная'
    };

    const alignmentTranslations = {
        'CENTER': 'По центру',
        'TOP_LEFT': 'Верх-лево',
        'TOP_CENTER': 'Верх-центр',
        'TOP_RIGHT': 'Верх-право',
        'MIDDLE_LEFT': 'Середина-лево',
        'MIDDLE_RIGHT': 'Середина-право',
        'BOTTOM_LEFT': 'Низ-лево',
        'BOTTOM_CENTER': 'Низ-центр',
        'BOTTOM_RIGHT': 'Низ-право'
    };

    const tiffCompressionTranslations = {
        'None': 'Без сжатия',
        'LZW': 'LZW (рекомендуемое)',
        'Deflate': 'ZIP/Deflate ',
        'PackBits': 'PackBits'
    };

    const printProfileTranslations = {
        'COATED_EUROPE': 'Мелованная бумага (Европа)',
        'UNCOATED_EUROPE': 'Немелованная бумага (Европа)',
        'COATED_NORTH_AMERICA': 'Мелованная бумага (Сев. Америка)',
        'COATED_JAPAN': 'Мелованная бумага (Япония)'
    };

    function localizeSelect(selectId, translations) {
        const selectElement = document.getElementById(selectId);
        if (!selectElement) return;

        selectElement.querySelectorAll('option').forEach(option => {
            const key = option.value;
            const originalText = option.text;
            if (translations[key]) {
                option.text = translations[key];
            } else if (translations[originalText]) {
                option.text = translations[originalText];
            }
        });
    }

    localizeSelect('orientation', orientationTranslations);
    localizeSelect('alignment', alignmentTranslations);
    localizeSelect('tiffCompression', tiffCompressionTranslations);
    localizeSelect('cmykProfilePath', printProfileTranslations);


    const colorPicker = document.getElementById('color-picker-input');
    const colorText = document.getElementById('color-text-input');

    colorPicker.addEventListener('input', function() {
        colorText.value = this.value;
    });

    colorText.addEventListener('input', function() {
        if (/^#[0-9a-f]{6}$/i.test(this.value)) {
            colorPicker.value = this.value;
        }
    });

    toggleOutputSettings();
});

function toggleOutputSettings() {
    const selectedFormat = document.querySelector('input[name="outputFormat"]:checked').value;
    const jpegSettings = document.getElementById('jpeg-settings');
    const tiffSettings = document.getElementById('tiff-settings');

    if (selectedFormat === 'JPEG') {
        jpegSettings.style.display = 'block';
        tiffSettings.style.display = 'none';
    } else if (selectedFormat === 'TIFF') {
        jpegSettings.style.display = 'none';
        tiffSettings.style.display = 'block';
    }
}
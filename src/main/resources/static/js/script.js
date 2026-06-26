document.addEventListener('DOMContentLoaded', function() {
    const STORAGE_KEY = 'proposal_draft';
    const CHECKLIST_KEY = 'proposal_checklist';

    let currentActiveEditor = null;
    let saveTimeout;

    // Storage Management
    const StorageManager = {
        saveDraft() {
            const fields = this.getFieldsData();
            Object.entries(fields).forEach(([fieldName, value]) => {
                fetch(`/proposal/${window.proposalId}/update-field`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                    body: `fieldName=${encodeURIComponent(fieldName)}&value=${encodeURIComponent(value)}`
                }).catch(e => console.error('Error saving field:', e));
            });
            this.showSaveNotification('✓ Документ сохранен в БД');
        },

        loadDraft() {
            // Draft is already loaded from server via Thymeleaf template
        },

        resetDraft() {
            if (confirm('Перезагрузить страницу?')) {
                location.reload();
            }
        },

        getMetaData() {
            return {
                dateInfo: document.getElementById('date-info')?.textContent || '',
                personInfo: document.getElementById('person-info')?.textContent || '',
                attentionName: document.getElementById('attention-name')?.textContent || ''
            };
        },

        getFieldsData() {
            const fields = {};
            document.querySelectorAll('[data-field]').forEach(el => {
                if (!el.classList.contains('stage-title') &&
                    !el.classList.contains('stage-subtitle') &&
                    !el.classList.contains('stage-text')) {
                    fields[el.getAttribute('data-field')] = el.innerHTML;
                }
            });
            return fields;
        },

        getStagesData() {
            const stages = [];
            document.querySelectorAll('.stage-block').forEach(stageEl => {
                const title = stageEl.querySelector('.stage-title')?.innerHTML || '';
                const subtitle = stageEl.querySelector('.stage-subtitle')?.innerHTML || '';
                const content = stageEl.querySelector('.stage-text')?.innerHTML || '';
                stages.push({ title, subtitle, content });
            });
            return stages;
        },

        getChecklistData() {
            const checklist = {};
            document.querySelectorAll('.section-checkbox').forEach(cb => {
                const sectionId = cb.getAttribute('data-section-id');
                checklist[sectionId] = cb.checked;
            });
            return checklist;
        },

        restoreMetaData(meta) {
            if (meta.dateInfo) document.getElementById('date-info').textContent = meta.dateInfo;
            if (meta.personInfo) document.getElementById('person-info').textContent = meta.personInfo;
            if (meta.attentionName) document.getElementById('attention-name').textContent = meta.attentionName;
        },

        restoreFieldsData(fields) {
            Object.entries(fields).forEach(([field, value]) => {
                const el = document.querySelector(`[data-field="${field}"]`);
                if (el && !el.classList.contains('stage-title') &&
                    !el.classList.contains('stage-subtitle') &&
                    !el.classList.contains('stage-text')) {
                    // Only restore if value is not empty to preserve default formatting
                    if (value && value.trim() !== '') {
                        el.innerHTML = value;
                    }
                }
            });
        },

        restoreChecklistData(checklist) {
            Object.entries(checklist).forEach(([sectionId, checked]) => {
                const checkbox = document.querySelector(`[data-section-id="${sectionId}"]`);
                if (checkbox) {
                    checkbox.checked = checked;
                    const item = checkbox.closest('.checklist-item');
                    if (item) {
                        if (checked) {
                            item.classList.add('completed');
                        } else {
                            item.classList.remove('completed');
                        }
                    }
                }
            });
        },

        showSaveNotification(message) {
            const notification = document.createElement('div');
            notification.className = 'save-notification';
            notification.textContent = message;
            document.body.appendChild(notification);
            setTimeout(() => {
                notification.classList.add('show');
            }, 10);
            setTimeout(() => {
                notification.classList.remove('show');
                setTimeout(() => notification.remove(), 300);
            }, 2000);
        }
    };

    // Format toolbar functionality
    const FormatManager = {
        init() {
            document.querySelectorAll('.toolbar-btn').forEach(button => {
                button.addEventListener('click', (e) => this.handleFormatClick(e));
            });
        },

        handleFormatClick(e) {
            e.preventDefault();
            const button = e.currentTarget;
            const command = button.getAttribute('data-command');
            const color = button.getAttribute('data-color');

            if (color) {
                document.execCommand('foreColor', false, color);
            } else if (command) {
                document.execCommand(command, false, null);
            }

            if (currentActiveEditor) {
                currentActiveEditor.focus();
            }
        }
    };

    // Content editable management
    const EditableManager = {
        init() {
            this.attachEditorListeners();
            this.attachHeaderListeners();
        },

        attachEditorListeners() {
            document.querySelectorAll('.section-input, .stage-title, .stage-subtitle, .stage-text').forEach(editor => {
                editor.addEventListener('focus', () => {
                    currentActiveEditor = editor;
                });

                editor.addEventListener('blur', () => {
                    currentActiveEditor = null;
                });

                editor.addEventListener('input', () => {
                    clearTimeout(saveTimeout);
                    saveTimeout = setTimeout(() => {
                        StorageManager.saveDraft();
                    }, 1000);
                });

                editor.addEventListener('paste', (e) => {
                    e.preventDefault();
                    const text = e.clipboardData.getData('text/plain');
                    document.execCommand('insertText', false, text);
                });
            });

            // Meta fields
            document.querySelectorAll('.meta-line, .attention-name').forEach(editor => {
                editor.addEventListener('focus', () => {
                    currentActiveEditor = editor;
                });

                editor.addEventListener('blur', () => {
                    currentActiveEditor = null;
                });

                editor.addEventListener('input', () => {
                    clearTimeout(saveTimeout);
                    saveTimeout = setTimeout(() => {
                        StorageManager.saveDraft();
                    }, 1000);
                });
            });
        },

        attachHeaderListeners() {
            const headerElements = document.querySelectorAll('.company-address, .company-contact-line a');
            headerElements.forEach(element => {
                element.addEventListener('focus', () => {
                    currentActiveEditor = element;
                });

                element.addEventListener('blur', () => {
                    currentActiveEditor = null;
                });

                element.addEventListener('input', () => {
                    clearTimeout(saveTimeout);
                    saveTimeout = setTimeout(() => {
                        StorageManager.saveDraft();
                    }, 1000);
                });
            });
        }
    };

    // Stage management
    const StageManager = {
        init() {
            this.attachStageControls();
            this.attachAddStageButton();
        },

        attachStageControls() {
            document.querySelectorAll('.stage-block').forEach(stageBlock => {
                const upBtn = stageBlock.querySelector('.btn-stage-up');
                const downBtn = stageBlock.querySelector('.btn-stage-down');
                const removeBtn = stageBlock.querySelector('.btn-stage-remove');

                if (upBtn) upBtn.addEventListener('click', () => this.moveStageUp(stageBlock));
                if (downBtn) downBtn.addEventListener('click', () => this.moveStageDown(stageBlock));
                if (removeBtn) removeBtn.addEventListener('click', () => this.removeStage(stageBlock));
            });
        },

        moveStageUp(stageBlock) {
            const container = document.getElementById('stages-container');
            const previousStage = stageBlock.previousElementSibling;
            if (previousStage && previousStage.classList.contains('stage-block')) {
                const fromIndex = Array.from(container.querySelectorAll('.stage-block')).indexOf(stageBlock);
                const toIndex = fromIndex - 1;
                container.insertBefore(stageBlock, previousStage);
                this.updateStageNumbers();
                this.notifyServerMove(fromIndex, toIndex);
            }
        },

        moveStageDown(stageBlock) {
            const container = document.getElementById('stages-container');
            const nextStage = stageBlock.nextElementSibling;
            if (nextStage && nextStage.classList.contains('stage-block')) {
                const fromIndex = Array.from(container.querySelectorAll('.stage-block')).indexOf(nextStage);
                const toIndex = fromIndex + 1;
                container.insertBefore(nextStage, stageBlock);
                this.updateStageNumbers();
                this.notifyServerMove(fromIndex, toIndex);
            }
        },

        removeStage(stageBlock) {
            if (confirm('Удалить этот этап?')) {
                const index = Array.from(document.querySelectorAll('.stage-block')).indexOf(stageBlock);
                stageBlock.remove();
                this.updateStageNumbers();

                if (index >= 0) {
                    fetch(`/proposal/${window.proposalId}/remove-stage`, {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                        body: `index=${index}`
                    }).catch(e => console.error('Error:', e));
                }
            }
        },

        attachAddStageButton() {
            const addBtn = document.getElementById('add-stage-btn');
            if (addBtn) {
                addBtn.addEventListener('click', () => this.addNewStage());
            }
        },

        addNewStage() {
            const container = document.getElementById('stages-container');
            const stageCount = container.querySelectorAll('.stage-block').length;
            const newStageNum = stageCount + 1;

            const stageHtml = `
                <div class="stage-block" data-stage-index="${stageCount}">
                    <div class="stage-number">${newStageNum}</div>
                    <div class="stage-content">
                        <div class="stage-header">
                            <div class="stage-title" contenteditable="true" data-field="title" spellcheck="true">Новый этап</div>
                            <div class="stage-subtitle" contenteditable="true" data-field="subtitle" spellcheck="true">описание</div>
                        </div>
                        <div class="stage-text" contenteditable="true" data-field="content" spellcheck="true">Описание этапа</div>
                    </div>
                    <div class="stage-controls">
                        <button class="btn-stage-up" title="Переместить вверх" data-action="up">⬆</button>
                        <button class="btn-stage-down" title="Переместить вниз" data-action="down">⬇</button>
                        <button class="btn-stage-remove" title="Удалить этап" data-action="remove">✕</button>
                    </div>
                </div>
            `;

            const tempDiv = document.createElement('div');
            tempDiv.innerHTML = stageHtml;
            const newStage = tempDiv.firstElementChild;
            container.appendChild(newStage);

            // Attach listeners to new stage
            EditableManager.attachEditorListeners();
            this.attachStageControls();

            fetch(`/proposal/${window.proposalId}/add-stage`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                body: `number=${newStageNum}&title=Новый этап&subtitle=описание&content=Описание этапа`
            }).catch(e => console.error('Error:', e));
        },

        updateStageNumbers() {
            document.querySelectorAll('.stage-block').forEach((block, index) => {
                const numberEl = block.querySelector('.stage-number');
                if (numberEl) {
                    numberEl.textContent = index + 1;
                }
                block.setAttribute('data-stage-index', index);
            });
        },

        notifyServerMove(fromIndex, toIndex) {
            fetch(`/proposal/${window.proposalId}/move-stage`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                body: `fromIndex=${fromIndex}&toIndex=${toIndex}`
            }).catch(e => console.error('Error moving stage:', e));
        }
    };

    // Checklist management
    const ChecklistManager = {
        init() {
            this.attachCheckboxListeners();
            this.attachChecklistItemListeners();
        },

        attachCheckboxListeners() {
            document.querySelectorAll('.section-checkbox').forEach(checkbox => {
                checkbox.addEventListener('change', (e) => {
                    const sectionId = checkbox.getAttribute('data-section-id');
                    const item = checkbox.closest('.checklist-item');

                    if (checkbox.checked) {
                        item.classList.add('completed');
                        this.updateSectionStatus(sectionId, true);
                    } else {
                        item.classList.remove('completed');
                        this.updateSectionStatus(sectionId, false);
                    }

                    StorageManager.saveDraft();
                });
            });
        },

        attachChecklistItemListeners() {
            document.querySelectorAll('.checklist-item').forEach(item => {
                item.addEventListener('click', (e) => {
                    if (e.target.tagName !== 'INPUT') {
                        const sectionId = item.getAttribute('data-section-id');
                        this.scrollToSection(sectionId);
                    }
                });
            });
        },

        scrollToSection(sectionId) {
            let targetElement = null;

            if (sectionId === '2') targetElement = document.getElementById('meta-section');
            else if (sectionId === '3') targetElement = document.getElementById('section-salutation');
            else if (sectionId === '4') targetElement = document.getElementById('section-introduction');
            else if (sectionId === '5') targetElement = document.getElementById('section-task');
            else if (sectionId === '6') targetElement = document.getElementById('stages-container');
            else if (sectionId === '7') targetElement = document.getElementById('section-timeline');
            else if (sectionId === '8') targetElement = document.getElementById('section-cost');
            else if (sectionId === '9') targetElement = document.getElementById('section-payment');
            else if (sectionId === '10') targetElement = document.getElementById('section-conclusion');

            if (targetElement) {
                targetElement.scrollIntoView({ behavior: 'smooth', block: 'start' });
            }
        },

        updateSectionStatus(sectionId, isCompleted) {
            const url = isCompleted ?
                `/proposal/${window.proposalId}/mark-completed` :
                `/proposal/${window.proposalId}/mark-incomplete`;

            fetch(url, {
                method: 'POST',
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                body: `sectionId=${sectionId}`
            }).catch(e => console.error('Error:', e));
        }
    };

    // Draft button handlers
    const DraftManager = {
        init() {
            const saveDraftBtn = document.getElementById('save-draft');
            const resetDraftBtn = document.getElementById('reset-draft');

            if (saveDraftBtn) {
                saveDraftBtn.addEventListener('click', () => StorageManager.saveDraft());
            }

            if (resetDraftBtn) {
                resetDraftBtn.addEventListener('click', () => StorageManager.resetDraft());
            }
        }
    };

    // Red phrases highlighter
    const RedPhraseHighlighter = {
        redPhrases: [
            '(этап лонг-листа или длинного списка)',
            'XX (кол-во)',
            'X-X недель/и',
            'XX',
            'X-X'
        ],

        init() {
            this.highlightAllStages();
            // Re-highlight when user stops typing
            document.querySelectorAll('.stage-text').forEach(el => {
                el.addEventListener('blur', () => this.highlightAllStages());
            });
        },

        highlightAllStages() {
            document.querySelectorAll('.stage-text').forEach((stageEl, index) => {
                if (index === 0) { // Only first stage
                    this.highlightPhrases(stageEl);
                }
            });
        },

        highlightPhrases(element) {
            const content = element.innerHTML;
            let newContent = content;

            this.redPhrases.forEach(phrase => {
                const regex = new RegExp(`(${phrase.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')})(?!<)`, 'g');
                newContent = newContent.replace(regex, '<span style="color: #d32f2f;">$1</span>');
            });

            if (newContent !== content && element !== document.activeElement) {
                element.innerHTML = newContent;
            }
        }
    };

    // Initialize everything
    // FormatManager.init(); // Disabled - using proposal-editor.html formatting instead
    EditableManager.init();
    StageManager.init();
    ChecklistManager.init();
    DraftManager.init();
    RedPhraseHighlighter.init();

    // Highlight red phrases
    RedPhraseHighlighter.highlightAllStages();

    // Add notification styles
    const style = document.createElement('style');
    style.textContent = `
        .save-notification {
            position: fixed;
            bottom: 20px;
            right: 20px;
            background: #4caf50;
            color: white;
            padding: 12px 20px;
            border-radius: 4px;
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
            opacity: 0;
            transition: opacity 0.3s ease;
            z-index: 1000;
            font-size: 14px;
            font-weight: 500;
        }

        .save-notification.show {
            opacity: 1;
        }
    `;
    document.head.appendChild(style);
});

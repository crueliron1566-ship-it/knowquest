// Knowquest 前端应用 JavaScript

const API_BASE_URL = 'http://localhost:8080/api';

// 全局状态
let currentQuestionId = null;

// 初始化应用
document.addEventListener('DOMContentLoaded', function() {
    initNavigation();
    loadHomePage();
});

// 初始化导航
function initNavigation() {
    const navBtns = document.querySelectorAll('.nav-btn');
    navBtns.forEach(btn => {
        btn.addEventListener('click', function() {
            const view = this.dataset.view;
            switchView(view);
        });
    });
}

// 切换视图
function switchView(viewName) {
    // 更新导航按钮状态
    document.querySelectorAll('.nav-btn').forEach(btn => {
        btn.classList.remove('active');
        if (btn.dataset.view === viewName) {
            btn.classList.add('active');
        }
    });

    // 隐藏所有视图
    document.querySelectorAll('.view').forEach(view => {
        view.classList.remove('active');
    });

    // 显示目标视图
    const targetView = document.getElementById(viewName + '-view');
    if (targetView) {
        targetView.classList.add('active');
    }

    // 加载对应数据
    switch(viewName) {
        case 'home':
            loadHomePage();
            break;
        case 'questions':
            loadQuestions();
            break;
        case 'users':
            loadUsers();
            break;
        case 'tags':
            loadTags();
            break;
    }
}

// ==================== API 调用函数 ====================

// 通用 API 请求函数
async function apiRequest(endpoint, options = {}) {
    const url = `${API_BASE_URL}${endpoint}`;
    const config = {
        headers: {
            'Content-Type': 'application/json',
        },
        ...options
    };

    try {
        const response = await fetch(url, config);
        const data = await response.json();
        
        if (!response.ok) {
            throw new Error(data.message || '请求失败');
        }
        
        return data;
    } catch (error) {
        console.error('API 请求错误:', error);
        showToast(error.message, 'error');
        throw error;
    }
}

// ==================== 首页功能 ====================

async function loadHomePage() {
    try {
        // 加载统计数据
        const [questionsRes, answersRes, usersRes, tagsRes] = await Promise.all([
            apiRequest('/questions?page=1&size=100').catch(() => ({ data: [] })),
            apiRequest('/answers?page=1&size=100').catch(() => ({ data: [] })),
            apiRequest('/users?page=1&size=100').catch(() => ({ data: [] })),
            apiRequest('/tags').catch(() => ({ data: [] }))
        ]);

        document.getElementById('total-questions').textContent = 
            questionsRes.data ? questionsRes.data.length : 0;
        document.getElementById('total-answers').textContent = 
            answersRes.data ? answersRes.data.length : 0;
        document.getElementById('total-users').textContent = 
            usersRes.data ? usersRes.data.length : 0;
        document.getElementById('total-tags').textContent = 
            tagsRes.data ? tagsRes.data.length : 0;

        // 加载最新问题
        const recentQuestions = questionsRes.data ? questionsRes.data.slice(0, 5) : [];
        renderRecentQuestions(recentQuestions);
    } catch (error) {
        console.error('加载首页数据失败:', error);
    }
}

function renderRecentQuestions(questions) {
    const container = document.getElementById('recent-questions-list');
    if (!questions || questions.length === 0) {
        container.innerHTML = '<div class="empty-state"><h3>暂无问题</h3><p>成为第一个提问的人吧！</p></div>';
        return;
    }

    container.innerHTML = questions.map(q => `
        <div class="question-card" onclick="viewQuestion('${q.id}')">
            <h3>${escapeHtml(q.title)}</h3>
            <div class="question-meta">
                <span>👤 ${q.author ? q.author.username : '匿名'}</span>
                <span>💬 ${q.answerCount || 0} 回答</span>
                <span>👁️ ${q.viewCount || 0} 浏览</span>
            </div>
            ${q.tags && q.tags.length > 0 ? `
                <div style="margin-top: 10px;">
                    ${q.tags.map(t => `<span class="tag">${escapeHtml(t.name)}</span>`).join('')}
                </div>
            ` : ''}
        </div>
    `).join('');
}

// ==================== 问题功能 ====================

async function loadQuestions() {
    const container = document.getElementById('questions-list');
    container.innerHTML = '<div class="loading">加载中...</div>';

    try {
        const result = await apiRequest('/questions?page=1&size=100');
        const questions = result.data || [];
        
        if (!questions || questions.length === 0) {
            container.innerHTML = '<div class="empty-state"><h3>暂无问题</h3><p>成为第一个提问的人吧！</p></div>';
            return;
        }

        container.innerHTML = questions.map(q => `
            <div class="question-card" onclick="viewQuestion('${q.id}')">
                <h3>${escapeHtml(q.title)}</h3>
                <p style="color: #666; margin: 10px 0;">${escapeHtml(q.content || '').substring(0, 150)}${q.content && q.content.length > 150 ? '...' : ''}</p>
                <div class="question-meta">
                    <span>👤 ${q.author ? q.author.username : '匿名'}</span>
                    <span>📅 ${formatDate(q.createdAt)}</span>
                    <span>💬 ${q.answerCount || 0} 回答</span>
                    <span>👁️ ${q.viewCount || 0} 浏览</span>
                </div>
                ${q.tags && q.tags.length > 0 ? `
                    <div style="margin-top: 10px;">
                        ${q.tags.map(t => `<span class="tag">${escapeHtml(t.name)}</span>`).join('')}
                    </div>
                ` : ''}
            </div>
        `).join('');
    } catch (error) {
        container.innerHTML = '<div class="empty-state"><h3>加载失败</h3><p>请确保后端服务已启动</p></div>';
    }
}

async function viewQuestion(questionId) {
    currentQuestionId = questionId;
    switchView('question-detail');
    
    document.getElementById('question-detail').innerHTML = '<div class="loading">加载中...</div>';
    document.getElementById('answers-list').innerHTML = '<div class="loading">加载中...</div>';

    try {
        // 加载问题详情
        const questionRes = await apiRequest(`/questions/${questionId}`);
        const question = questionRes.data;
        
        if (question) {
            renderQuestionDetail(question);
        }

        // 加载答案列表
        const answersRes = await apiRequest(`/questions/${questionId}/answers`);
        const answers = answersRes.data || [];
        renderAnswers(answers);
    } catch (error) {
        document.getElementById('question-detail').innerHTML = 
            '<div class="empty-state"><h3>加载失败</h3><p>问题不存在或已被删除</p></div>';
    }
}

function renderQuestionDetail(question) {
    const container = document.getElementById('question-detail');
    container.innerHTML = `
        <h2>${escapeHtml(question.title)}</h2>
        <div class="question-meta" style="margin-bottom: 20px;">
            <span>👤 ${question.author ? question.author.username : '匿名'}</span>
            <span>📅 ${formatDate(question.createdAt)}</span>
            <span>👁️ ${question.viewCount || 0} 浏览</span>
        </div>
        <div class="question-content">${escapeHtml(question.content)}</div>
        ${question.tags && question.tags.length > 0 ? `
            <div>
                ${question.tags.map(t => `<span class="tag">${escapeHtml(t.name)}</span>`).join('')}
            </div>
        ` : ''}
    `;
}

function renderAnswers(answers) {
    const container = document.getElementById('answers-list');
    document.getElementById('answer-count').textContent = answers ? answers.length : 0;

    if (!answers || answers.length === 0) {
        container.innerHTML = '<div class="empty-state"><h3>暂无回答</h3><p>成为第一个回答的人吧！</p></div>';
        return;
    }

    container.innerHTML = answers.map(a => `
        <div class="answer-card ${a.isAccepted ? 'accepted' : ''}">
            <div class="answer-content">${escapeHtml(a.content)}</div>
            <div class="answer-meta">
                <span>👤 ${a.author ? a.author.username : '匿名'} | 📅 ${formatDate(a.createdAt)}</span>
                <div>
                    ${!a.isAccepted ? `<button class="accept-btn" onclick="acceptAnswer('${a.id}')">✓ 采纳</button>` : '<span style="color: #28a745;">✓ 已采纳</span>'}
                </div>
            </div>
        </div>
    `).join('');
}

async function submitQuestion(event) {
    event.preventDefault();
    
    const title = document.getElementById('question-title').value;
    const content = document.getElementById('question-content').value;
    const tagsInput = document.getElementById('question-tags').value;
    const authorName = document.getElementById('question-author').value;

    // 先创建或获取用户
    let userId = 'user_' + Date.now();
    try {
        const userRes = await apiRequest('/users', {
            method: 'POST',
            body: JSON.stringify({
                id: userId,
                username: authorName,
                email: authorName + '@example.com'
            })
        });
        userId = userRes.data.id;
    } catch (error) {
        // 用户可能已存在，继续使用生成的 ID
    }

    // 处理标签
    let tags = [];
    if (tagsInput.trim()) {
        const tagNames = tagsInput.split(',').map(t => t.trim()).filter(t => t);
        for (const tagName of tagNames) {
            try {
                const tagRes = await apiRequest('/tags', {
                    method: 'POST',
                    body: JSON.stringify({
                        id: 'tag_' + tagName.replace(/\s/g, '_'),
                        name: tagName
                    })
                });
                tags.push(tagRes.data);
            } catch (error) {
                // 标签可能已存在
            }
        }
    }

    // 创建问题
    try {
        const questionData = {
            id: 'q_' + Date.now(),
            title: title,
            content: content,
            author: { id: userId, username: authorName },
            tags: tags,
            status: 'open'
        };

        await apiRequest('/questions', {
            method: 'POST',
            body: JSON.stringify(questionData)
        });

        showToast('问题发布成功！', 'success');
        document.getElementById('ask-form').reset();
        switchView('questions');
    } catch (error) {
        showToast('发布失败：' + error.message, 'error');
    }
}

async function submitAnswer(event) {
    event.preventDefault();
    
    const content = document.getElementById('answer-content').value;
    const authorName = document.getElementById('answer-author').value;

    // 先创建或获取用户
    let userId = 'user_' + Date.now();
    try {
        const userRes = await apiRequest('/users', {
            method: 'POST',
            body: JSON.stringify({
                id: userId,
                username: authorName,
                email: authorName + '@example.com'
            })
        });
        userId = userRes.data.id;
    } catch (error) {
        // 用户可能已存在
    }

    try {
        const answerData = {
            id: 'a_' + Date.now(),
            questionId: currentQuestionId,
            content: content,
            author: { id: userId, username: authorName }
        };

        await apiRequest('/answers', {
            method: 'POST',
            body: JSON.stringify(answerData)
        });

        showToast('答案提交成功！', 'success');
        document.getElementById('answer-content').value = '';
        document.getElementById('answer-author').value = '';
        viewQuestion(currentQuestionId); // 刷新答案列表
    } catch (error) {
        showToast('提交失败：' + error.message, 'error');
    }
}

async function acceptAnswer(answerId) {
    try {
        await apiRequest(`/answers/${answerId}/accept`, {
            method: 'POST'
        });
        showToast('答案已采纳！', 'success');
        viewQuestion(currentQuestionId); // 刷新答案列表
    } catch (error) {
        showToast('采纳失败：' + error.message, 'error');
    }
}

function searchQuestions() {
    const keyword = document.getElementById('question-search').value.toLowerCase();
    const cards = document.querySelectorAll('.question-card');
    
    cards.forEach(card => {
        const text = card.textContent.toLowerCase();
        card.style.display = text.includes(keyword) ? 'block' : 'none';
    });
}

// ==================== 用户功能 ====================

async function loadUsers() {
    const container = document.getElementById('users-list');
    container.innerHTML = '<div class="loading">加载中...</div>';

    try {
        const result = await apiRequest('/users?page=1&size=100');
        const users = result.data || [];
        
        if (!users || users.length === 0) {
            container.innerHTML = '<div class="empty-state"><h3>暂无用户</h3></div>';
            return;
        }

        container.innerHTML = users.map(u => `
            <div class="user-card">
                <div class="user-avatar">${(u.username || 'U')[0].toUpperCase()}</div>
                <div class="user-info">
                    <h3>${escapeHtml(u.username)}</h3>
                    <p style="color: #666;">${u.email || '未设置邮箱'}</p>
                    <div class="user-stats">
                        <span>⭐ 声誉：${u.reputation || 0}</span>
                        <span>📅 注册：${formatDate(u.createdAt)}</span>
                    </div>
                </div>
            </div>
        `).join('');
    } catch (error) {
        container.innerHTML = '<div class="empty-state"><h3>加载失败</h3><p>请确保后端服务已启动</p></div>';
    }
}

function showCreateUserForm() {
    document.getElementById('create-user-form').style.display = 'block';
}

function hideCreateUserForm() {
    document.getElementById('create-user-form').style.display = 'none';
}

async function submitUser(event) {
    event.preventDefault();
    
    const username = document.getElementById('user-username').value;
    const email = document.getElementById('user-email').value;

    try {
        await apiRequest('/users', {
            method: 'POST',
            body: JSON.stringify({
                id: 'user_' + Date.now(),
                username: username,
                email: email || username + '@example.com'
            })
        });

        showToast('用户创建成功！', 'success');
        document.getElementById('create-user-form').reset();
        hideCreateUserForm();
        loadUsers();
    } catch (error) {
        showToast('创建失败：' + error.message, 'error');
    }
}

// ==================== 标签功能 ====================

async function loadTags() {
    const container = document.getElementById('tags-list');
    container.innerHTML = '<div class="loading">加载中...</div>';

    try {
        const result = await apiRequest('/tags');
        const tags = result.data || [];
        
        if (!tags || tags.length === 0) {
            container.innerHTML = '<div class="empty-state"><h3>暂无标签</h3></div>';
            return;
        }

        container.innerHTML = tags.map(t => `
            <div class="tag-card" onclick="viewTagQuestions('${t.name}')" style="cursor: pointer;">
                <div>
                    <h3>#${escapeHtml(t.name)}</h3>
                    <p style="color: #666; margin-top: 5px;">${escapeHtml(t.description || '暂无描述')}</p>
                </div>
                <span class="tag-count">${t.questionCount || 0} 个问题</span>
            </div>
        `).join('');
    } catch (error) {
        container.innerHTML = '<div class="empty-state"><h3>加载失败</h3><p>请确保后端服务已启动</p></div>';
    }
}

function viewTagQuestions(tagName) {
    switchView('questions');
    document.getElementById('question-search').value = tagName;
    searchQuestions();
}

function showCreateTagForm() {
    document.getElementById('create-tag-form').style.display = 'block';
}

function hideCreateTagForm() {
    document.getElementById('create-tag-form').style.display = 'none';
}

async function submitTag(event) {
    event.preventDefault();
    
    const name = document.getElementById('tag-name').value;
    const description = document.getElementById('tag-description').value;

    try {
        await apiRequest('/tags', {
            method: 'POST',
            body: JSON.stringify({
                id: 'tag_' + name.replace(/\s/g, '_'),
                name: name,
                description: description
            })
        });

        showToast('标签创建成功！', 'success');
        document.getElementById('create-tag-form').reset();
        hideCreateTagForm();
        loadTags();
    } catch (error) {
        showToast('创建失败：' + error.message, 'error');
    }
}

// ==================== 工具函数 ====================

function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

function formatDate(dateStr) {
    if (!dateStr) return '未知时间';
    const date = new Date(dateStr);
    return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

function showToast(message, type = 'info') {
    const toast = document.getElementById('toast');
    toast.textContent = message;
    toast.className = 'toast show ' + type;
    
    setTimeout(() => {
        toast.className = 'toast';
    }, 3000);
}

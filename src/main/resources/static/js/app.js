/**
 * Online Examination System - Frontend JavaScript
 * Handles all client-side logic, API calls, and page navigation
 */

// ==========================================
// Global Variables
// ==========================================

const API_BASE = '/api';
let currentUser = null;
let currentExam = null;
let currentSession = null;
let examTimer = null;
let examStartTime = null;

// ==========================================
// Page Navigation
// ==========================================

/**
 * Show a specific page and hide others
 */
function showPage(pageId) {
    document.querySelectorAll('.page').forEach(page => {
        page.style.display = 'none';
    });
    document.getElementById(pageId).style.display = 'block';
}

/**
 * Navigate to login page
 */
function goToLogin() {
    showPage('loginPage');
    updateNavBar();
}

/**
 * Navigate to register page
 */
function goToRegister() {
    showPage('registerPage');
    updateNavBar();
}

/**
 * Navigate to home page
 */
function goToHome() {
    showPage('homePage');
    loadExamsPreview();
    updateNavBar();
}

/**
 * Navigate to exams list
 */
function goToExams() {
    showPage('examsPage');
    loadExams();
    updateNavBar();
}

/**
 * Navigate to exam taker page
 */
function goToExam(examId) {
    currentExam = examId;
    showPage('examPage');
    loadExamForTaking(examId);
}

/**
 * Navigate to results page
 */
function goToResults() {
    showPage('resultsPage');
    loadResults();
    updateNavBar();
}

/**
 * Navigate to admin dashboard
 */
function goToAdminDashboard() {
    if (!currentUser || currentUser.roleId !== '1') {
        alert('You do not have permission to access admin dashboard');
        return;
    }
    showPage('adminDashboard');
    loadAdminData();
    updateNavBar();
}

// ==========================================
// Authentication
// ==========================================

/**
 * User Login
 */
document.addEventListener('DOMContentLoaded', function() {
    const loginForm = document.getElementById('loginForm');
    if (loginForm) {
        loginForm.addEventListener('submit', async function(e) {
            e.preventDefault();
            const username = document.getElementById('loginUsername').value;
            const password = document.getElementById('loginPassword').value;

            try {
                const response = await fetch(`${API_BASE}/auth/login`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({ username, password })
                });

                const data = await response.json();

                if (data.success) {
                    // Store token in localStorage
                    localStorage.setItem('token', data.data.token);
                    localStorage.setItem('user', JSON.stringify(data.data));
                    currentUser = data.data;
                    
                    showAlert('Login successful!', 'success');
                    setTimeout(() => goToHome(), 1000);
                } else {
                    showAlert(data.message || 'Login failed', 'danger');
                }
            } catch (error) {
                console.error('Login error:', error);
                showAlert('An error occurred during login', 'danger');
            }
        });
    }

    const registerForm = document.getElementById('registerForm');
    if (registerForm) {
        registerForm.addEventListener('submit', async function(e) {
            e.preventDefault();
            const registerData = {
                username: document.getElementById('regUsername').value,
                email: document.getElementById('regEmail').value,
                password: document.getElementById('regPassword').value,
                firstName: document.getElementById('firstName').value,
                lastName: document.getElementById('lastName').value
            };

            try {
                const response = await fetch(`${API_BASE}/auth/register`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify(registerData)
                });

                const data = await response.json();

                if (data.success) {
                    showAlert('Registration successful! Please login.', 'success');
                    setTimeout(() => goToLogin(), 1500);
                } else {
                    showAlert(data.message || 'Registration failed', 'danger');
                }
            } catch (error) {
                console.error('Registration error:', error);
                showAlert('An error occurred during registration', 'danger');
            }
        });
    }

    // Initialize app
    initializeApp();
});

/**
 * Initialize the application
 */
function initializeApp() {
    // Check if user is already logged in
    const storedUser = localStorage.getItem('user');
    if (storedUser) {
        currentUser = JSON.parse(storedUser);
    }

    updateNavBar();
    
    // Set up logout
    const logoutLink = document.getElementById('logoutLink');
    if (logoutLink) {
        logoutLink.addEventListener('click', function(e) {
            e.preventDefault();
            logout();
        });
    }

    goToHome();
}

/**
 * Logout user
 */
function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    currentUser = null;
    showAlert('Logged out successfully', 'success');
    updateNavBar();
    goToHome();
}

// ==========================================
// Navigation Bar Updates
// ==========================================

/**
 * Update navigation bar based on login status
 */
function updateNavBar() {
    const loginLink = document.getElementById('loginLink');
    const registerLink = document.getElementById('registerLink');
    const logoutLink = document.getElementById('logoutLink');
    const adminNav = document.getElementById('adminNav');
    const resultNav = document.getElementById('resultNav');

    if (currentUser) {
        loginLink.style.display = 'none';
        registerLink.style.display = 'none';
        logoutLink.style.display = 'block';
        
        if (currentUser.roleId === '1') {  // Admin role
            adminNav.style.display = 'block';
        }
        
        if (currentUser.roleId === '2') {  // Student role
            resultNav.style.display = 'block';
        }
    } else {
        loginLink.style.display = 'block';
        registerLink.style.display = 'block';
        logoutLink.style.display = 'none';
        adminNav.style.display = 'none';
        resultNav.style.display = 'none';
    }
}

// ==========================================
// Exam Management
// ==========================================

/**
 * Load exams preview on home page
 */
async function loadExamsPreview() {
    try {
        const response = await fetch(`${API_BASE}/exams/published`, {
            headers: getAuthHeader()
        });
        const data = await response.json();

        if (data.success) {
            const exams = data.data.slice(0, 3); // Show only 3 exams
            // Display exams (implementation depends on your markup)
        }
    } catch (error) {
        console.error('Error loading exams:', error);
    }
}

/**
 * Load all exams
 */
async function loadExams() {
    const examsList = document.getElementById('examsList');
    examsList.innerHTML = '<div class="loading"><div class="spinner-border" role="status"></div></div>';

    try {
        const response = await fetch(`${API_BASE}/exams/published`, {
            headers: getAuthHeader()
        });
        const data = await response.json();

        if (data.success) {
            const exams = data.data;
            examsList.innerHTML = '';

            if (exams.length === 0) {
                examsList.innerHTML = '<p class="col-12">No exams available</p>';
                return;
            }

            exams.forEach(exam => {
                const examCard = document.createElement('div');
                examCard.className = 'col-md-6 col-lg-4 mb-4';
                examCard.innerHTML = `
                    <div class="card exam-card h-100">
                        <div class="card-header">
                            <h5>${exam.examName}</h5>
                            ${exam.isPublished ? '<span class="exam-badge published">Published</span>' : ''}
                        </div>
                        <div class="card-body">
                            <p class="text-muted"><strong>Subject:</strong> ${exam.subject || 'N/A'}</p>
                            <p><strong>Questions:</strong> ${exam.totalQuestions}</p>
                            <p><strong>Duration:</strong> ${exam.durationMinutes} minutes</p>
                            <p><strong>Total Marks:</strong> ${exam.totalMarks}</p>
                            <p class="text-muted text-truncate" title="${exam.description}">
                                <strong>Description:</strong> ${exam.description || 'N/A'}
                            </p>
                        </div>
                        <div class="card-footer">
                            <button class="btn btn-primary w-100" onclick="goToExam(${exam.examId})">
                                <i class="fas fa-play"></i> Start Exam
                            </button>
                        </div>
                    </div>
                `;
                examsList.appendChild(examCard);
            });
        }
    } catch (error) {
        console.error('Error loading exams:', error);
        examsList.innerHTML = '<p class="col-12 text-danger">Error loading exams</p>';
    }
}

/**
 * Load exam for taking
 */
async function loadExamForTaking(examId) {
    try {
        // First, fetch exam details
        const examResponse = await fetch(`${API_BASE}/exams/${examId}`, {
            headers: getAuthHeader()
        });
        const examData = await examResponse.json();

        if (!examData.success) {
            showAlert('Failed to load exam', 'danger');
            return;
        }

        currentExam = examData.data;
        document.getElementById('examTitle').textContent = currentExam.examName;

        // Start exam session
        startExamSession(examId);

        // Load questions
        loadExamQuestions(examId);

        // Start timer
        startExamTimer(currentExam.durationMinutes);

    } catch (error) {
        console.error('Error loading exam:', error);
        showAlert('Error loading exam', 'danger');
    }
}

/**
 * Start an exam session
 */
async function startExamSession(examId) {
    try {
        // This would need to be implemented in your backend
        // For now, we'll use client-side session management
        examStartTime = new Date();
        currentSession = {
            examId: examId,
            startTime: examStartTime,
            answers: {}
        };
    } catch (error) {
        console.error('Error starting session:', error);
    }
}

/**
 * Load exam questions
 */
async function loadExamQuestions(examId) {
    try {
        const response = await fetch(`${API_BASE}/questions/exam/${examId}`, {
            headers: getAuthHeader()
        });
        const data = await response.json();

        if (data.success && data.data) {
            const questions = Array.isArray(data.data) ? data.data : [];
            if (questions.length === 0) {
                showAlert('No questions available for this exam', 'warning');
                return;
            }
            displayExamQuestions(questions);
        } else {
            showAlert(data.message || 'Failed to load questions', 'danger');
        }
    } catch (error) {
        console.error('Error loading questions:', error);
        showAlert('Error loading questions: ' + error.message, 'danger');
    }
}

/**
 * Display exam questions
 */
function displayExamQuestions(questions) {
    const container = document.getElementById('questionsContainer');
    const navigator = document.getElementById('questionNavigator');
    
    container.innerHTML = '';
    navigator.innerHTML = '<div class="question-nav-grid">';

    questions.forEach((question, index) => {
        // Add question
        const questionDiv = document.createElement('div');
        questionDiv.className = 'question-card';
        questionDiv.id = `question-${question.questionId}`;
        questionDiv.innerHTML = `
            <div class="question-number">Question ${index + 1}</div>
            <div class="question-text">${question.questionText}</div>
        `;

        if (question.questionType === 'MULTIPLE_CHOICE') {
            const options = [
                { label: 'A', value: question.optionA },
                { label: 'B', value: question.optionB },
                { label: 'C', value: question.optionC },
                { label: 'D', value: question.optionD }
            ];

            options.forEach(option => {
                const optionDiv = document.createElement('div');
                optionDiv.className = 'option';
                optionDiv.innerHTML = `
                    <input type="radio" id="opt_${question.questionId}_${option.label}" 
                           name="question_${question.questionId}" value="${option.label}">
                    <label for="opt_${question.questionId}_${option.label}">${option.label}. ${option.value}</label>
                `;
                optionDiv.addEventListener('click', function() {
                    currentSession.answers[question.questionId] = option.label;
                });
                questionDiv.appendChild(optionDiv);
            });
        }

        container.appendChild(questionDiv);

        // Add navigator button
        const navBtn = document.createElement('button');
        navBtn.className = 'nav-question-btn unanswered';
        navBtn.textContent = index + 1;
        navBtn.addEventListener('click', function() {
            document.getElementById(`question-${question.questionId}`).scrollIntoView();
            updateNavigator(question.questionId);
        });
        navigator.appendChild(navBtn);
    });

    navigator.innerHTML += '</div>';
}

/**
 * Update question navigator
 */
function updateNavigator(currentQuestionId) {
    document.querySelectorAll('.nav-question-btn').forEach(btn => {
        btn.classList.remove('current');
    });
    // Find and highlight current button
    const buttons = document.querySelectorAll('.nav-question-btn');
    buttons.forEach((btn, index) => {
        if (index === currentQuestionId - 1) {
            btn.classList.add('current');
        }
    });
}

// ==========================================
// Exam Timer
// ==========================================

/**
 * Start exam timer and handle auto-submit
 */
function startExamTimer(durationMinutes) {
    const timerDisplay = document.getElementById('timerDisplay');
    let remainingSeconds = durationMinutes * 60;

    examTimer = setInterval(function() {
        remainingSeconds--;

        const minutes = Math.floor(remainingSeconds / 60);
        const seconds = remainingSeconds % 60;
        timerDisplay.textContent = `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`;

        // Change timer color as time runs out
        const timerElement = document.getElementById('examTimer');
        if (remainingSeconds <= 60) {
            timerElement.classList.add('critical');
        } else if (remainingSeconds <= 300) {
            timerElement.classList.add('warning');
        }

        // Auto-submit when time expires
        if (remainingSeconds === 0) {
            clearInterval(examTimer);
            showAlert('Time is up! Exam will be submitted automatically.', 'info');
            submitExam();
        }
    }, 1000);
}

/**
 * Submit exam
 */
async function submitExam() {
    clearInterval(examTimer);

    try {
        // Here you would submit the exam to the backend
        // For now, show results
        const resultData = {
            examId: currentExam.examId,
            answers: currentSession.answers
        };

        // Calculate result (this would be done on server)
        await calculateResult();

        showPage('resultDetailPage');
    } catch (error) {
        console.error('Error submitting exam:', error);
        showAlert('Error submitting exam', 'danger');
    }
}

// Add submit button listener
document.addEventListener('click', function(e) {
    if (e.target && e.target.id === 'submitExamBtn') {
        if (confirm('Are you sure you want to submit the exam?')) {
            submitExam();
        }
    }
});

// ==========================================
// Results
// ==========================================

/**
 * Load student results
 */
async function loadResults() {
    const resultsList = document.getElementById('resultsList');
    resultsList.innerHTML = '<div class="loading col-12"><div class="spinner-border" role="status"></div></div>';

    try {
        if (!currentUser) {
            resultsList.innerHTML = '<p class="col-12">Please login to view results</p>';
            return;
        }

        const response = await fetch(`${API_BASE}/results/student/${currentUser.userId}`, {
            headers: getAuthHeader()
        });
        const data = await response.json();

        if (data.success && data.data) {
            resultsList.innerHTML = '';
            
            if (data.data.length === 0) {
                resultsList.innerHTML = '<p class="col-12">No results available yet</p>';
                return;
            }

            data.data.forEach(result => {
                const resultCard = document.createElement('div');
                resultCard.className = 'col-md-6 col-lg-4';
                const statusClass = result.status === 'PASS' ? 'result-pass' : 'result-fail';
                resultCard.innerHTML = `
                    <div class="card result-card">
                        <div class="card-header bg-info text-white">
                            <h6 class="mb-0">${result.examName}</h6>
                        </div>
                        <div class="card-body">
                            <p><strong>Score:</strong> <span class="result-score text-primary">${result.obtainedMarks}/${result.totalMarks}</span></p>
                            <p><strong>Percentage:</strong> <span class="result-percentage text-info">${result.percentage.toFixed(2)}%</span></p>
                            <p><strong>Status:</strong> <span class="result-status ${statusClass}">${result.status}</span></p>
                            <p><strong>Correct:</strong> ${result.correctAnswers}/${result.totalQuestions}</p>
                            <p class="text-muted small">${new Date(result.submittedAt).toLocaleString()}</p>
                        </div>
                    </div>
                `;
                resultsList.appendChild(resultCard);
            });
        }
    } catch (error) {
        console.error('Error loading results:', error);
        resultsList.innerHTML = '<p class="col-12 text-danger">Error loading results</p>';
    }
}

/**
 * Calculate and display result
 */
async function calculateResult() {
    // This would be implemented based on your server response
    // For now, show mock results
    const resultExamName = document.getElementById('resultExamName');
    const resultScore = document.getElementById('resultScore');
    const resultPercentage = document.getElementById('resultPercentage');
    const resultStatus = document.getElementById('resultStatus');
    const resultCorrect = document.getElementById('resultCorrect');

    resultExamName.textContent = currentExam.examName;
    resultScore.textContent = '75/100';
    resultPercentage.textContent = '75%';
    resultStatus.textContent = 'PASS';
    resultStatus.classList.add('result-status', 'pass');
    resultCorrect.textContent = '15';
}

// ==========================================
// Admin Functions
// ==========================================

/**
 * Load admin dashboard data
 */
async function loadAdminData() {
    // Load exams for admin
    try {
        const response = await fetch(`${API_BASE}/exams`, {
            headers: getAuthHeader()
        });
        const data = await response.json();

        if (data.success) {
            displayAdminExams(data.data);
        }
    } catch (error) {
        console.error('Error loading admin data:', error);
    }
}

/**
 * Display exams in admin panel
 */
function displayAdminExams(exams) {
    const examsTable = document.getElementById('examsTable') || document.createElement('div');
    examsTable.id = 'examsTable';
    
    examsTable.innerHTML = `
        <table class="table table-striped">
            <thead>
                <tr>
                    <th>Exam Name</th>
                    <th>Subject</th>
                    <th>Questions</th>
                    <th>Published</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                ${exams.map(exam => `
                    <tr>
                        <td>${exam.examName}</td>
                        <td>${exam.subject}</td>
                        <td>${exam.totalQuestions}</td>
                        <td><span class="badge ${exam.isPublished ? 'bg-success' : 'bg-secondary'}">${exam.isPublished ? 'Yes' : 'No'}</span></td>
                        <td>
                            <button class="btn btn-sm btn-warning" onclick="editExam(${exam.examId})">Edit</button>
                            <button class="btn btn-sm btn-danger" onclick="deleteExam(${exam.examId})">Delete</button>
                        </td>
                    </tr>
                `).join('')}
            </tbody>
        </table>
    `;
}

// ==========================================
// Utility Functions
// ==========================================

/**
 * Get authorization header with JWT token
 */
function getAuthHeader() {
    const token = localStorage.getItem('token');
    return token ? {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
    } : {
        'Content-Type': 'application/json'
    };
}

/**
 * Show alert message
 */
function showAlert(message, type = 'info') {
    // Create alert element
    const alertDiv = document.createElement('div');
    alertDiv.className = `alert alert-${type} alert-dismissible fade show`;
    alertDiv.innerHTML = `
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    `;

    // Insert at top of page
    const container = document.querySelector('.container') || document.body;
    container.insertBefore(alertDiv, container.firstChild);

    // Auto-dismiss after 5 seconds
    setTimeout(() => {
        alertDiv.remove();
    }, 5000);
}

/**
 * Format date
 */
function formatDate(dateString) {
    return new Date(dateString).toLocaleDateString();
}

/**
 * Format time
 */
function formatTime(seconds) {
    const mins = Math.floor(seconds / 60);
    const secs = seconds % 60;
    return `${mins}:${secs.toString().padStart(2, '0')}`;
}

console.log('Online Examination System initialized');

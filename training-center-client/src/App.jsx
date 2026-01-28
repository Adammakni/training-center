import React, { useState, useEffect } from 'react';
import { BrowserRouter as Router, Routes, Route, Link, Navigate } from 'react-router-dom';
import { Navbar, Nav, Container, Button } from 'react-bootstrap';
import CourseList from './components/CourseList';
import StudentList from './components/StudentList';
import EnrollmentUI from './components/EnrollmentUI';
import StudentDashboard from './components/StudentDashboard';
import Login from './components/Login';
import Register from './components/Register';
import Profile from './components/Profile';
import Schedule from './components/Schedule';

const Home = () => (
  <div className="container mt-5 text-center py-5">
    <div className="glass-card-react p-5 rounded-5 shadow-lg">
      <h1 className="display-3 fw-bold bg-primary text-white d-inline-block px-4 py-2 rounded-4 mb-4">🏫</h1>
      <h1 className="display-4 fw-bold mb-3">Training Center Portal</h1>
      <p className="lead text-muted mb-5">Welcome to the future of learning. Manage your academic journey with ease.</p>
      <div className="d-flex justify-content-center gap-3">
        <Link to="/courses" className="btn btn-primary btn-lg rounded-pill px-5 shadow">Browse Courses</Link>
        <Link to="/portal" className="btn btn-outline-primary btn-lg rounded-pill px-5">Student Portal</Link>
      </div>
    </div>
  </div>
);

function App() {
  const [user, setUser] = useState(null);

  useEffect(() => {
    const savedUser = localStorage.getItem('currentStudent');
    if (savedUser) {
      setUser(JSON.parse(savedUser));
    }
  }, []);

  const handleLogout = () => {
    localStorage.removeItem('currentStudent');
    setUser(null);
    window.location.href = '/login';
  };

  return (
    <Router>
      <div className="app-wrapper min-vh-100 bg-light">
        <Navbar bg="white" expand="lg" className="shadow-sm py-3 sticky-top">
          <Container>
            <Navbar.Brand as={Link} to="/" className="fw-bold text-primary fs-4">
              ✨ Training Center
            </Navbar.Brand>
            <Navbar.Toggle aria-controls="basic-navbar-nav" />
            <Navbar.Collapse id="basic-navbar-nav">
              <Nav className="ms-auto align-items-center">
                <Nav.Link as={Link} to="/" className="px-3 fw-medium">Home</Nav.Link>
                <Nav.Link as={Link} to="/courses" className="px-3 fw-medium text-dark">Courses</Nav.Link>

                {!user ? (
                  <>
                    <Nav.Link as={Link} to="/login" className="px-3 fw-medium text-dark">Login</Nav.Link>
                    <Nav.Link as={Link} to="/register" className="px-3 fw-medium text-dark">Register</Nav.Link>
                  </>
                ) : (
                  <>
                    <Nav.Link as={Link} to="/portal" className="px-3 fw-medium text-primary fw-bold">
                      <i className="bi bi-person-circle me-1"></i>Portal
                    </Nav.Link>
                    <Nav.Link as={Link} to="/schedule" className="px-3 fw-medium text-dark">Schedule</Nav.Link>
                    <Nav.Link as={Link} to="/profile" className="px-3 fw-medium text-dark">Profile</Nav.Link>
                    <Nav.Link as={Link} to="/enroll" className="px-3 fw-medium text-dark">Enrollment</Nav.Link>
                    <Button variant="outline-danger" className="ms-lg-3 rounded-pill px-4 btn-sm" onClick={handleLogout}>
                      Logout
                    </Button>
                  </>
                )}

                <a href="http://localhost:9090/login" className="btn btn-primary ms-lg-3 rounded-pill px-4">Admin Login</a>
              </Nav>
            </Navbar.Collapse>
          </Container>
        </Navbar>

        <Container className="py-4">
          <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/courses" element={<CourseList />} />
            <Route path="/portal" element={user ? <StudentDashboard /> : <Navigate to="/login" />} />
            <Route path="/schedule" element={user ? <Schedule /> : <Navigate to="/login" />} />
            <Route path="/profile" element={user ? <Profile /> : <Navigate to="/login" />} />
            <Route path="/login" element={<Login onLogin={(u) => setUser(u)} />} />
            <Route path="/register" element={<Register />} />
            <Route path="/enroll" element={user ? <EnrollmentUI /> : <Navigate to="/login" />} />
            <Route path="/students" element={<StudentList />} />
          </Routes>
        </Container>
      </div>
    </Router>
  );
}

export default App;

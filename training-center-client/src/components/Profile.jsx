import React, { useState, useEffect } from 'react';
import { profileService } from '../services/api';
import { Form, Button, Card, Row, Col, Alert, Spinner } from 'react-bootstrap';

const Profile = () => {
    const [profile, setProfile] = useState({
        firstName: '',
        lastName: '',
        email: ''
    });
    const [passwords, setPasswords] = useState({
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
    });
    const [loading, setLoading] = useState(true);
    const [updating, setUpdating] = useState(false);
    const [message, setMessage] = useState(null);
    const [error, setError] = useState(null);

    useEffect(() => {
        profileService.get()
            .then(res => {
                setProfile({
                    firstName: res.data.firstName || '',
                    lastName: res.data.lastName || '',
                    email: res.data.email || ''
                });
            })
            .catch(err => console.error('Failed to fetch profile:', err))
            .finally(() => setLoading(false));
    }, []);

    const handleProfileChange = (e) => {
        setProfile({ ...profile, [e.target.name]: e.target.value });
    };

    const handlePasswordChange = (e) => {
        setPasswords({ ...passwords, [e.target.name]: e.target.value });
    };

    const updateProfile = async (e) => {
        e.preventDefault();
        setUpdating(true);
        setMessage(null);
        setError(null);
        try {
            await profileService.update(profile);
            setMessage({ type: 'success', text: 'Profile updated successfully! ✨' });

            // Update local student info if needed
            const currentStudent = JSON.parse(localStorage.getItem('currentStudent'));
            if (currentStudent) {
                currentStudent.firstName = profile.firstName;
                currentStudent.lastName = profile.lastName;
                localStorage.setItem('currentStudent', JSON.stringify(currentStudent));
            }
        } catch (err) {
            setError('Failed to update profile. Please try again.');
        } finally {
            setUpdating(false);
        }
    };

    const changePassword = async (e) => {
        e.preventDefault();
        if (passwords.newPassword !== passwords.confirmPassword) {
            setError('New passwords do not match!');
            return;
        }
        setUpdating(true);
        setMessage(null);
        setError(null);
        try {
            await profileService.changePassword(passwords.oldPassword, passwords.newPassword);
            setMessage({ type: 'success', text: 'Password changed successfully! 🔐' });
            setPasswords({ oldPassword: '', newPassword: '', confirmPassword: '' });
        } catch (err) {
            setError(err.response?.data || 'Failed to change password. Old password may be incorrect.');
        } finally {
            setUpdating(false);
        }
    };

    if (loading) return <div className="text-center mt-5"><Spinner animation="border" /></div>;

    return (
        <div className="container mt-5 animate__animated animate__fadeIn">
            <Row className="justify-content-center">
                <Col lg={10}>
                    <div className="glass-card-react p-5 rounded-5 shadow-lg border-0 bg-white">
                        <div className="text-center mb-5">
                            <div className="bg-primary text-white rounded-circle d-inline-flex align-items-center justify-content-center mb-3 shadow" style={{ width: '80px', height: '80px' }}>
                                <i className="bi bi-person-gear fs-1"></i>
                            </div>
                            <h2 className="fw-bold">Manage Your Profile</h2>
                            <p className="text-muted">Keep your information and account secure</p>
                        </div>

                        {message && <Alert variant={message.type} className="rounded-4 mb-4 shadow-sm">{message.text}</Alert>}
                        {error && <Alert variant="danger" className="rounded-4 mb-4 shadow-sm">{error}</Alert>}

                        <Row className="g-5">
                            <Col md={6}>
                                <h5 className="fw-bold mb-4 d-flex align-items-center">
                                    <i className="bi bi-info-circle me-2 text-primary"></i> Personal Information
                                </h5>
                                <Form onSubmit={updateProfile}>
                                    <Form.Group className="mb-3">
                                        <Form.Label className="small fw-bold">First Name</Form.Label>
                                        <Form.Control
                                            name="firstName"
                                            value={profile.firstName}
                                            onChange={handleProfileChange}
                                            className="rounded-pill px-4"
                                            required
                                        />
                                    </Form.Group>
                                    <Form.Group className="mb-3">
                                        <Form.Label className="small fw-bold">Last Name</Form.Label>
                                        <Form.Control
                                            name="lastName"
                                            value={profile.lastName}
                                            onChange={handleProfileChange}
                                            className="rounded-pill px-4"
                                            required
                                        />
                                    </Form.Group>
                                    <Form.Group className="mb-4">
                                        <Form.Label className="small fw-bold">Email Address</Form.Label>
                                        <Form.Control
                                            type="email"
                                            name="email"
                                            value={profile.email}
                                            onChange={handleProfileChange}
                                            className="rounded-pill px-4"
                                            required
                                        />
                                    </Form.Group>
                                    <Button type="submit" variant="primary" className="rounded-pill px-5 shadow-sm" disabled={updating}>
                                        Save Changes
                                    </Button>
                                </Form>
                            </Col>

                            <Col md={6} className="border-start-md">
                                <h5 className="fw-bold mb-4 d-flex align-items-center">
                                    <i className="bi bi-shield-lock me-2 text-primary"></i> Change Password
                                </h5>
                                <Form onSubmit={changePassword}>
                                    <Form.Group className="mb-3">
                                        <Form.Label className="small fw-bold">Current Password</Form.Label>
                                        <Form.Control
                                            type="password"
                                            name="oldPassword"
                                            value={passwords.oldPassword}
                                            onChange={handlePasswordChange}
                                            className="rounded-pill px-4"
                                            placeholder="••••••••"
                                            required
                                        />
                                    </Form.Group>
                                    <Form.Group className="mb-3">
                                        <Form.Label className="small fw-bold">New Password</Form.Label>
                                        <Form.Control
                                            type="password"
                                            name="newPassword"
                                            value={passwords.newPassword}
                                            onChange={handlePasswordChange}
                                            className="rounded-pill px-4"
                                            placeholder="••••••••"
                                            required
                                        />
                                    </Form.Group>
                                    <Form.Group className="mb-4">
                                        <Form.Label className="small fw-bold">Confirm New Password</Form.Label>
                                        <Form.Control
                                            type="password"
                                            name="confirmPassword"
                                            value={passwords.confirmPassword}
                                            onChange={handlePasswordChange}
                                            className="rounded-pill px-4"
                                            placeholder="••••••••"
                                            required
                                        />
                                    </Form.Group>
                                    <Button type="submit" variant="outline-primary" className="rounded-pill px-5 shadow-sm" disabled={updating}>
                                        Update Password
                                    </Button>
                                </Form>
                            </Col>
                        </Row>
                    </div>
                </Col>
            </Row>
        </div>
    );
};

export default Profile;

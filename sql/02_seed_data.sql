-- ============================================================================
-- ShareBite Sample Seed Data
-- Default demo password for all seeded accounts: "ShareBite@123"
-- Salted SHA-256 format used by PasswordUtil: "<saltBase64>:<hashBase64>"
-- (Seeded with known test hash; AuthService also supports re-seeding or registration)
-- ============================================================================

USE sharebite_db;

-- 1. Users (1 Admin, 2 Donors, 2 Receivers, 2 Delivery Persons)
INSERT INTO users (id, name, email, password_hash, phone, role, status) VALUES
(1, 'Asha Admin',        'admin@sharebite.org',    'c2hhcmViaXRlLXNhbHQ=:kyonMm6GkLRYkyvshnC/Fu6kWLxI4HeKSuFxqUG4lyk=', '9800000001', 'ADMIN',           'APPROVED'),
(2, 'Grand Palace Hotel','donor1@sharebite.org',   'c2hhcmViaXRlLXNhbHQ=:kyonMm6GkLRYkyvshnC/Fu6kWLxI4HeKSuFxqUG4lyk=', '9800000002', 'DONOR',           'APPROVED'),
(3, 'Annapurna Caterers','donor2@sharebite.org',   'c2hhcmViaXRlLXNhbHQ=:kyonMm6GkLRYkyvshnC/Fu6kWLxI4HeKSuFxqUG4lyk=', '9800000003', 'DONOR',           'APPROVED'),
(4, 'Shanti Old Age Home','receiver1@sharebite.org','c2hhcmViaXRlLXNhbHQ=:kyonMm6GkLRYkyvshnC/Fu6kWLxI4HeKSuFxqUG4lyk=', '9800000004', 'RECEIVER',        'APPROVED'),
(5, 'Balaji Anath Ashram','receiver2@sharebite.org','c2hhcmViaXRlLXNhbHQ=:kyonMm6GkLRYkyvshnC/Fu6kWLxI4HeKSuFxqUG4lyk=', '9800000005', 'RECEIVER',        'PENDING'),
(6, 'Ravi Volunteer',    'delivery1@sharebite.org','c2hhcmViaXRlLXNhbHQ=:kyonMm6GkLRYkyvshnC/Fu6kWLxI4HeKSuFxqUG4lyk=', '9800000006', 'DELIVERY_PERSON', 'APPROVED'),
(7, 'Meena Rider',       'delivery2@sharebite.org','c2hhcmViaXRlLXNhbHQ=:kyonMm6GkLRYkyvshnC/Fu6kWLxI4HeKSuFxqUG4lyk=', '9800000007', 'DELIVERY_PERSON', 'APPROVED');

-- 2. Profiles (Bengaluru coordinates for realistic Haversine testing)
INSERT INTO donor_profiles (user_id, organization_name, donor_type, address, latitude, longitude) VALUES
(2, 'Grand Palace Hotel', 'Hotel',    'MG Road, Bengaluru',          12.975600, 77.606600),
(3, 'Annapurna Caterers', 'Caterer',  'Jayanagar 4th Block, Bengaluru', 12.929900, 77.583800);

INSERT INTO receiver_profiles (user_id, organization_name, receiver_type, capacity_servings, address, latitude, longitude) VALUES
(4, 'Shanti Old Age Home', 'Old Age Home', 120, 'Indiranagar, Bengaluru',  12.978400, 77.640800),
(5, 'Balaji Anath Ashram', 'Orphanage',     80, 'Koramangala, Bengaluru',  12.935200, 77.624500);

INSERT INTO delivery_profiles (user_id, vehicle_type, is_available, current_lat, current_lng) VALUES
(6, 'Two-Wheeler', TRUE, 12.971600, 77.594600),
(7, 'Van',         TRUE, 12.950000, 77.610000);

-- 3. Food Donations
INSERT INTO food_donations
(id, donor_id, claimed_by_receiver_id, food_name, food_type, quantity_servings, prepared_time, best_before_time, pickup_window, pickup_address, latitude, longitude, notes, safety_checked, status)
VALUES
(1, 2, NULL, 'Veg Pulao & Paneer Curry', 'VEG', 60, NOW() - INTERVAL 1 HOUR, NOW() + INTERVAL 5 HOUR, '7:00 PM - 9:00 PM', 'MG Road, Bengaluru', 12.975600, 77.606600, 'Packed in clean steel containers', TRUE, 'POSTED'),
(2, 3, NULL, 'Masala Dosa & Sambar',     'VEG', 45, NOW() - INTERVAL 30 MINUTE, NOW() + INTERVAL 4 HOUR, '8:00 PM - 9:30 PM', 'Jayanagar 4th Block, Bengaluru', 12.929900, 77.583800, 'Bring insulated bags', TRUE, 'POSTED'),
(3, 2, 4,    'Chicken Biryani',          'NON_VEG', 50, NOW() - INTERVAL 2 HOUR, NOW() + INTERVAL 3 HOUR, '6:30 PM - 8:00 PM', 'MG Road, Bengaluru', 12.975600, 77.606600, 'Hot & sealed', TRUE, 'CLAIMED'),
(4, 3, 4,    'Chapati & Dal Tadka',      'VEG', 80, NOW() - INTERVAL 6 HOUR, NOW() - INTERVAL 1 HOUR, '1:00 PM - 3:00 PM', 'Jayanagar, Bengaluru', 12.929900, 77.583800, 'Delivered on time', TRUE, 'DELIVERED');

-- 4. Delivery Tasks
INSERT INTO delivery_tasks (id, donation_id, delivery_person_id, status, assigned_at, picked_up_at, delivered_at) VALUES
(1, 3, NULL, 'OPEN',      NULL, NULL, NULL),
(2, 4, 6,    'DELIVERED', NOW() - INTERVAL 5 HOUR, NOW() - INTERVAL 4 HOUR, NOW() - INTERVAL 3 HOUR);

-- 5. Notifications
INSERT INTO notifications (user_id, title, message, is_read) VALUES
(4, 'New Food Nearby', 'Grand Palace Hotel posted 60 servings of Veg Pulao & Paneer Curry.', FALSE),
(6, 'Pickup Available', 'Claimed Chicken Biryani (50 servings) needs delivery to Shanti Old Age Home.', FALSE);

-- 6. Feedback
INSERT INTO feedback (donation_id, from_user_id, rating, comment) VALUES
(4, 4, 5, 'Fresh, warm food delivered promptly. Thank you!');

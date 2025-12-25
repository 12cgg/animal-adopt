use animaladopt;

INSERT INTO `user_account` (`username`, `password`, `email`, `phone`, `address`, `occupation`, `experience`, `profile_pic`)
VALUES ('admin', '123456', 'admin@example.com', '1234567890', '123 Test St, Test City', 'Engineer', 'Has kept cats and dogs for 5 years', NULL);

INSERT INTO `seller` (`name`, `contact_info`, `location`) VALUES ('Happy Pets Seller', 'seller@example.com | 555-555', '123 Pet Lane');

INSERT INTO `pet_type` (`name`) VALUES ('Dog'), ('Cat'), ('Bird'), ('Small Mammal');

INSERT INTO `pet` (`name`, `type_id`, `age`, `gender`, `breed`, `health_status`, `personality_description`, `adoption_requirements`, `adopted_status`, `seller_id`)
VALUES ('Buddy', 1, 3, 'M', 'Labrador', 'Good health, neutered', 'Friendly and energetic', 'Requires daily exercise', 0, 1);

INSERT INTO `pet_image` (`pet_id`, `url`, `caption`, `is_primary`) VALUES (1, 'https://example.com/images/buddy1.jpg', 'Buddy main photo', 1);

INSERT INTO `vaccination_record` (`pet_id`, `vaccine_name`, `date_administered`, `notes`) VALUES (1, 'Rabies', '2024-06-01', 'Next due 2025-06-01');

INSERT INTO `adoption_request` (`request_number`, `user_id`, `pet_id`, `address`, `occupation`, `experience`, `status`)
VALUES ('REQ-0001', 1, 1, '123 Test St, Test City', 'Engineer', 'Has kept cats and dogs for 5 years', 'PENDING');

INSERT INTO `adoption_env_photos` (`request_id`, `url`, `description`) VALUES (1, 'https://example.com/envs/testhome1.jpg', 'Living room with pet area');

INSERT INTO `message` (`user_id`, `message_type`, `message_content`, `is_read`) VALUES (1, 'NOTIFICATION', 'Your adoption application REQ-0001 has been received.', 0);

INSERT INTO `evaluation` (`user_id`, `pet_id`, `health_rating`, `process_rating`, `service_rating`, `comment`) VALUES (1, 1, 5, 5, 5, 'Buddy is great and the adoption process was smooth.');

INSERT INTO `evaluation_images` (`evaluation_id`, `url`) VALUES (1, 'https://example.com/evals/buddy_review1.jpg');

INSERT INTO `conversation` (`user_id`, `seller_id`, `is_unread`) VALUES (1, 1, 1);
INSERT INTO `conversation_message` (`conversation_id`, `sender_type`, `sender_id`, `message_content`) VALUES (1, 'USER', 1, 'Hello, I am interested in Buddy. Is he still available?');

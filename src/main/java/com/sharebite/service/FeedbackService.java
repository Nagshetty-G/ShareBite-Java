package com.sharebite.service;

import com.sharebite.dao.FeedbackDao;
import com.sharebite.model.Feedback;
import com.sharebite.util.SessionManager;

/** Service for submitting post-delivery ratings and feedback. */
public class FeedbackService {
    private final FeedbackDao feedbackDao = new FeedbackDao();

    public Feedback submitFeedback(int donationId, int fromUserId, int rating, String comment) {
        Feedback f = new Feedback();
        f.setDonationId(donationId);
        f.setFromUserId(fromUserId);
        f.setRating(rating);
        f.setComment(comment);
        if (SessionManager.getInstance().isDemoMode()) {
            return f;
        }
        return feedbackDao.save(f);
    }
}

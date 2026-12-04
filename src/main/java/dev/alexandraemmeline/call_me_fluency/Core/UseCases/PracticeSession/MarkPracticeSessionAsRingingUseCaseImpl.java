package dev.alexandraemmeline.call_me_fluency.Core.UseCases.PracticeSession;

import dev.alexandraemmeline.call_me_fluency.Core.Domains.PracticeSessionDomain;
import dev.alexandraemmeline.call_me_fluency.Core.Exceptions.PracticeSessionNotFoundException;
import dev.alexandraemmeline.call_me_fluency.Core.Gateway.NotificationGateway;
import dev.alexandraemmeline.call_me_fluency.Core.Gateway.PracticeSessionRepositoryGateway;

public class MarkPracticeSessionAsRingingUseCaseImpl implements MarkPracticeSessionAsRingingUseCase {

    private final PracticeSessionRepositoryGateway practiceSessionRepositoryGateway;
    private final NotificationGateway notificationGateway;

    public MarkPracticeSessionAsRingingUseCaseImpl(PracticeSessionRepositoryGateway practiceSessionRepositoryGateway, NotificationGateway notificationGateway) {
        this.practiceSessionRepositoryGateway = practiceSessionRepositoryGateway;
        this.notificationGateway = notificationGateway;
    }


    @Override
    public PracticeSessionDomain execute(Long practiceSessionId) {

        PracticeSessionDomain practiceSessionDomain = practiceSessionRepositoryGateway.findById(practiceSessionId)
                .orElseThrow(() -> new PracticeSessionNotFoundException());

        practiceSessionDomain.markAsRinging();

        PracticeSessionDomain savedSession = practiceSessionRepositoryGateway.save(practiceSessionDomain);

        Long userId = savedSession.getUser().getId();
        notificationGateway.notifyUser(userId, "Your practice session is waiting for you!");

        return savedSession;

    }
}

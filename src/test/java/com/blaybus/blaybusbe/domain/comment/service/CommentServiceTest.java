package com.blaybus.blaybusbe.domain.comment.service;

import com.blaybus.blaybusbe.domain.comment.repository.AnswerRepository;
import com.blaybus.blaybusbe.domain.feedback.entity.TaskFeedback;
import com.blaybus.blaybusbe.domain.feedback.repository.TaskFeedbackRepository;
import com.blaybus.blaybusbe.domain.task.entity.Task;
import com.blaybus.blaybusbe.domain.user.entity.User;
import com.blaybus.blaybusbe.domain.user.repository.UserRepository;
import com.blaybus.blaybusbe.global.exception.CustomException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class CommentServiceTest {

    private static final long MENTOR_ID = 1L, MENTEE_ID = 2L, OTHER_ID = 99L, FEEDBACK_ID = 10L;

    private final AnswerRepository answerRepository = mock(AnswerRepository.class);
    private final TaskFeedbackRepository feedbackRepository = mock(TaskFeedbackRepository.class);
    private final CommentService commentService = new CommentService(
            answerRepository, feedbackRepository, mock(UserRepository.class), mock(ApplicationEventPublisher.class));

    @BeforeEach
    void setUp() {
        User mentor = mock(User.class);
        when(mentor.getId()).thenReturn(MENTOR_ID);
        User mentee = mock(User.class);
        when(mentee.getId()).thenReturn(MENTEE_ID);
        Task task = mock(Task.class);
        when(task.getMentee()).thenReturn(mentee);
        TaskFeedback feedback = mock(TaskFeedback.class);
        when(feedback.getMentor()).thenReturn(mentor);
        when(feedback.getTask()).thenReturn(task);
        when(feedbackRepository.findById(FEEDBACK_ID)).thenReturn(Optional.of(feedback));
        when(answerRepository.findByFeedbackIdOrderByCreatedAtAsc(FEEDBACK_ID)).thenReturn(List.of());
    }

    @Test
    void 피드백의_멘토와_멘티는_댓글을_조회할_수_있다() {
        assertThat(commentService.getComments(MENTOR_ID, FEEDBACK_ID)).isEmpty();
        assertThat(commentService.getComments(MENTEE_ID, FEEDBACK_ID)).isEmpty();
    }

    @Test
    void 관계없는_사용자는_댓글을_조회할_수_없다() {
        assertThatThrownBy(() -> commentService.getComments(OTHER_ID, FEEDBACK_ID))
                .isInstanceOf(CustomException.class);
        verify(answerRepository, never()).findByFeedbackIdOrderByCreatedAtAsc(anyLong());
    }
}

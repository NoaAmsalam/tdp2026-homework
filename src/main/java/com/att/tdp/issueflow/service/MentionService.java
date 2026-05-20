package com.att.tdp.issueflow.service;

import com.att.tdp.issueflow.model.Mention;
import com.att.tdp.issueflow.model.User;
import com.att.tdp.issueflow.repository.MentionRepository;
import com.att.tdp.issueflow.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class MentionService {

    private final MentionRepository mentionRepo;
    private final UserRepository userRepo;

    // Regex to find @username patterns in text
    private static final Pattern MENTION_PATTERN = Pattern.compile("@(\\w+)");

    public MentionService(MentionRepository mentionRepo, UserRepository userRepo) {
        this.mentionRepo = mentionRepo;
        this.userRepo = userRepo;
    }

    // מחלץ @usernames מתוכן ושומר mentions
    @Transactional
    public void processMentions(Long commentId, String content) {
        // מוחק mentions ישנים (למקרה של update)
        mentionRepo.deleteByCommentId(commentId);

        // מוצא את כל ה-@usernames
        Set<String> usernames = new HashSet<>();
        Matcher matcher = MENTION_PATTERN.matcher(content);
        while (matcher.find()) {
            usernames.add(matcher.group(1).toLowerCase());
        }

        // מחפש users לפי username (case-insensitive)
        for (String username : usernames) {
            userRepo.findByUsername(username).ifPresent(user -> {
                Mention mention = new Mention();
                mention.setCommentId(commentId);
                mention.setUserId(user.getId());
                mentionRepo.save(mention);
            });
        }
    }

    // מחזיר את ה-mentioned users לתגובה מסוימת
    public List<Map<String, Object>> getMentionedUsers(Long commentId) {
        List<Mention> mentions = mentionRepo.findByCommentId(commentId);
        return mentions.stream().map(m -> {
            User user = userRepo.findById(m.getUserId()).orElse(null);
            if (user == null) return null;
            Map<String, Object> map = new HashMap<>();
            map.put("id", user.getId());
            map.put("username", user.getUsername());
            map.put("fullName", user.getFullName());
            return map;
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    // מחזיר כל ה-comments שבהם user הוזכר
    public List<Mention> getMentionsForUser(Long userId) {
        return mentionRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }
}

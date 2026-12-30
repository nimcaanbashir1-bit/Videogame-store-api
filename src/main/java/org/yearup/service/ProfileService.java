package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

@Service
public class ProfileService
{
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository)
    {
        this.profileRepository = profileRepository;
    }

    //==== Create an empty profile when someone registers (already here)
    public Profile create(Profile profile)
    {
        return profileRepository.save(profile);
    }

    //==== Get one user's profile, or null if there isn't one
    public Profile getByUserId(int userId)
    {
        return profileRepository.findById(userId).orElse(null);
    }

    //==== Save changes, always to the logged-in user's own profile
    public Profile update(int userId, Profile profile)
    {
        profile.setUserId(userId);
        return profileRepository.save(profile);
    }
}

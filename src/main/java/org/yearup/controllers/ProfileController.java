package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Profile;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;

// only logged in users can use anything in this class
@RestController
@RequestMapping("profile")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ProfileController
{
    private final ProfileService profileService;
    private final UserService userService;

    public ProfileController(ProfileService profileService, UserService userService)
    {
        this.profileService = profileService;
        this.userService = userService;
    }

    //==== GET /profile
    @GetMapping("")
    public Profile getProfile(Principal principal)
    {
        Profile profile = profileService.getByUserId(getUserId(principal));

        if (profile == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        return profile;
    }

    //==== PUT /profile
    @PutMapping("")
    public Profile updateProfile(@RequestBody Profile profile, Principal principal)
    {
        return profileService.update(getUserId(principal), profile);
    }

    //==== Find the id of whoever is logged in
    private int getUserId(Principal principal)
    {
        return userService.getIdByUsername(principal.getName());
    }
}